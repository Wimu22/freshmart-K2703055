package lk.freshmart.ui;

import java.util.LinkedHashMap;
import java.util.Map;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055ValidationException;

/**
 * Customer registration form (report section 2.2).
 *
 * <p>Collects the five details required by the brief. When "Create account"
 * is pressed, the customer service checks every field at once; each problem
 * is shown in red under its own field. On success the new customer is logged
 * in and taken to the shop.</p>
 */
public class K2703055RegisterView {

    private final K2703055AppContext context;
    private final K2703055Navigator navigator;
    private final ScrollPane root = new ScrollPane();

    /** Field name (as used in validation errors) -> form field. */
    private final Map<String, K2703055FormField> fields = new LinkedHashMap<>();

    /**
     * Builds the registration screen.
     *
     * @param context   shared services and session
     * @param navigator used to move to the next screen
     */
    public K2703055RegisterView(K2703055AppContext context, K2703055Navigator navigator) {
        this.context = context;
        this.navigator = navigator;

        fields.put("nic", K2703055FormField.text("NIC", "991234567V or 200012345678"));
        fields.put("fullName", K2703055FormField.text("Full name", "e.g. Kamala Silva"));
        fields.put("contactNumber", K2703055FormField.text("Contact number", "10 digits, e.g. 0771234567"));
        fields.put("deliveryAddress", K2703055FormField.text("Delivery address", "House no., street, city"));
        fields.put("email", K2703055FormField.text("Email", "name@example.com"));

        root.setContent(buildPage());
        root.setFitToWidth(true);
        root.getStyleClass().add("page-scroll");
    }

    /**
     * Returns the node to show in the window.
     *
     * @return the screen's root node
     */
    public Parent getRoot() {
        return root;
    }

    private VBox buildPage() {
        Label brand = new Label("FreshMart");
        brand.getStyleClass().add("login-brand");
        Label heading = new Label("Create your account");
        heading.getStyleClass().add("page-title");
        Label subheading = new Label("All fields are required. You will log in with your NIC.");
        subheading.getStyleClass().add("muted-text");

        VBox form = new VBox();
        form.getStyleClass().add("form");
        fields.values().forEach(field -> form.getChildren().add(field.getRoot()));

        Button create = new Button("Create account");
        create.getStyleClass().add("primary-button");
        create.setMaxWidth(Double.MAX_VALUE);
        create.setDefaultButton(true);
        create.setOnAction(event -> register());

        Label question = new Label("Already registered?");
        question.getStyleClass().add("muted-text");
        Hyperlink back = new Hyperlink("Back to log in");
        back.getStyleClass().add("link");
        back.setOnAction(event -> navigator.showLogin());
        HBox backRow = new HBox(question, back);
        backRow.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(brand, heading, subheading, form, create, backRow);
        card.getStyleClass().addAll("card", "form-card");

        VBox page = new VBox(card);
        page.getStyleClass().add("centered-page");
        page.setAlignment(Pos.TOP_CENTER);
        return page;
    }

    private void register() {
        K2703055FormField.clearErrors(fields);
        try {
            K2703055Customer customer = context.getCustomerService().register(
                    fields.get("nic").getText(),
                    fields.get("fullName").getText(),
                    fields.get("contactNumber").getText(),
                    fields.get("deliveryAddress").getText(),
                    fields.get("email").getText());
            context.setCurrentCustomer(customer);
            navigator.showCustomerHome();
        } catch (K2703055ValidationException e) {
            K2703055FormField.showErrors(fields, e.getFieldErrors());
        }
    }
}
