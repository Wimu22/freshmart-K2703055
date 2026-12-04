package lk.freshmart.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055ValidationException;

/**
 * Customer "Account" screen (report section 2.2): view and update account
 * details.
 *
 * <p>The NIC is shown but cannot be edited, because it identifies the
 * account. The other four fields are validated by the customer service when
 * "Save changes" is pressed; each problem appears under its own field and
 * nothing is saved until every field is valid.</p>
 */
public class K2703055AccountView {

    private final K2703055AppContext context;
    private final Consumer<K2703055Customer> onSaved;
    private final ScrollPane root = new ScrollPane();
    private final Map<String, K2703055FormField> fields = new LinkedHashMap<>();
    private final Label message = new Label();

    /**
     * Builds the screen for the logged-in customer.
     *
     * @param context shared services and session
     * @param onSaved called after a successful save (e.g. to update the sidebar name)
     */
    public K2703055AccountView(K2703055AppContext context, Consumer<K2703055Customer> onSaved) {
        this.context = context;
        this.onSaved = onSaved;
        K2703055Customer customer = context.getCurrentCustomer();

        K2703055FormField nicField = K2703055FormField.text("NIC", "");
        nicField.setText(customer.getNic());
        ((TextField) nicField.getInput()).setEditable(false);
        nicField.getInput().getStyleClass().add("read-only");
        Label nicHint = new Label("Your NIC identifies your account and cannot be changed.");
        nicHint.getStyleClass().add("hint-text");

        fields.put("fullName", K2703055FormField.text("Full name", "e.g. Kamala Silva"));
        fields.put("contactNumber", K2703055FormField.text("Contact number", "10 digits, e.g. 0771234567"));
        fields.put("deliveryAddress", K2703055FormField.text("Delivery address", "House no., street, city"));
        fields.put("email", K2703055FormField.text("Email", "name@example.com"));
        fillFrom(customer);

        Label title = new Label("My account");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Keep your contact and delivery details up to date.");
        subtitle.getStyleClass().add("muted-text");

        message.getStyleClass().add("success-text");
        message.setVisible(false);
        message.setManaged(false);

        Button save = new Button("Save changes");
        save.getStyleClass().add("primary-button");
        save.setDefaultButton(true);
        save.setOnAction(event -> save());

        VBox form = new VBox(nicField.getRoot(), nicHint);
        form.getStyleClass().add("form");
        fields.values().forEach(field -> form.getChildren().add(field.getRoot()));

        VBox card = new VBox(form, save);
        card.getStyleClass().addAll("card", "form-card");

        VBox page = new VBox(new VBox(title, subtitle), message, card);
        page.getStyleClass().add("page");
        root.setContent(page);
        root.setFitToWidth(true);
        root.getStyleClass().add("page-scroll");
    }

    /**
     * Returns the page node.
     *
     * @return the screen's root node
     */
    public Node getRoot() {
        return root;
    }

    private void fillFrom(K2703055Customer customer) {
        fields.get("fullName").setText(customer.getFullName());
        fields.get("contactNumber").setText(customer.getContactNumber());
        fields.get("deliveryAddress").setText(customer.getDeliveryAddress());
        fields.get("email").setText(customer.getEmail());
    }

    private void save() {
        K2703055FormField.clearErrors(fields);
        message.setVisible(false);
        message.setManaged(false);
        try {
            K2703055Customer updated = context.getCustomerService().updateAccount(
                    context.getCurrentCustomer().getNic(),
                    fields.get("fullName").getText(),
                    fields.get("contactNumber").getText(),
                    fields.get("deliveryAddress").getText(),
                    fields.get("email").getText());
            fillFrom(updated);
            message.setText("Your details were saved.");
            message.setVisible(true);
            message.setManaged(true);
            onSaved.accept(updated);
        } catch (K2703055ValidationException e) {
            K2703055FormField.showErrors(fields, e.getFieldErrors());
        }
    }
}
