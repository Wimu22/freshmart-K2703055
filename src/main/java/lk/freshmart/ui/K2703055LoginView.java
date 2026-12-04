package lk.freshmart.ui;

import java.util.Map;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.service.K2703055AdminAuthService;

/**
 * The login screen: a photo on the left and, on the right, a Customer /
 * Admin choice with the matching login form.
 *
 * <p>Customers log in with their NIC (assumption 12); the administrator uses
 * the fixed demo login (assumption 11). Errors are shown inline under the
 * field that caused them. "Create an account" opens the registration form.</p>
 */
public class K2703055LoginView {

    private final K2703055AppContext context;
    private final K2703055Navigator navigator;

    private final HBox root = new HBox();
    private final StackPane formArea = new StackPane();

    private final K2703055FormField nicField = K2703055FormField.text("NIC", "e.g. 991234567V or 200012345678");
    private final K2703055FormField usernameField = K2703055FormField.text("Username", "admin");
    private final K2703055FormField passwordField = new K2703055FormField("Password", new PasswordField());

    /**
     * Builds the login screen.
     *
     * @param context   shared services and session
     * @param navigator used to move to the next screen
     */
    public K2703055LoginView(K2703055AppContext context, K2703055Navigator navigator) {
        this.context = context;
        this.navigator = navigator;
        root.getStyleClass().add("login-root");

        StackPane photo = K2703055Images.cover(K2703055Images.load("login.jpg"),
                "Fresh groceries, delivered to your door.", 0, 0);
        photo.getStyleClass().add("login-photo");
        HBox.setHgrow(photo, Priority.ALWAYS);
        photo.setMaxWidth(Double.MAX_VALUE);

        root.getChildren().addAll(photo, buildPanel());
    }

    /**
     * Returns the node to show in the window.
     *
     * @return the screen's root node
     */
    public Parent getRoot() {
        return root;
    }

    /** Builds the right-hand panel: heading, role choice and form. */
    private VBox buildPanel() {
        Label brand = new Label("FreshMart");
        brand.getStyleClass().add("login-brand");
        Label heading = new Label("Welcome back");
        heading.getStyleClass().add("page-title");
        Label subheading = new Label("Log in to shop fresh groceries or manage the store.");
        subheading.getStyleClass().add("muted-text");
        subheading.setWrapText(true);

        ToggleGroup roles = new ToggleGroup();
        ToggleButton customer = roleButton("Customer", roles);
        ToggleButton admin = roleButton("Admin", roles);
        HBox roleSwitch = new HBox(customer, admin);
        roleSwitch.getStyleClass().add("segmented");

        VBox customerForm = buildCustomerForm();
        VBox adminForm = buildAdminForm();
        formArea.getChildren().setAll(customerForm);

        roles.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                oldToggle.setSelected(true); // always keep one role selected
            } else {
                formArea.getChildren().setAll(newToggle == admin ? adminForm : customerForm);
            }
        });
        customer.setSelected(true);

        VBox panel = new VBox(brand, heading, subheading, roleSwitch, formArea);
        panel.getStyleClass().add("login-panel");
        panel.setAlignment(Pos.CENTER_LEFT);
        return panel;
    }

    private static ToggleButton roleButton(String text, ToggleGroup group) {
        ToggleButton button = new ToggleButton(text);
        button.setToggleGroup(group);
        button.getStyleClass().add("segment");
        button.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(button, Priority.ALWAYS);
        return button;
    }

    /** Customer form: NIC, log in button and "Create an account" link. */
    private VBox buildCustomerForm() {
        Button login = new Button("Log in");
        login.getStyleClass().add("primary-button");
        login.setMaxWidth(Double.MAX_VALUE);
        login.setOnAction(event -> loginCustomer());
        ((TextField) nicField.getInput()).setOnAction(event -> loginCustomer());

        Label question = new Label("New to FreshMart?");
        question.getStyleClass().add("muted-text");
        Hyperlink register = new Hyperlink("Create an account");
        register.getStyleClass().add("link");
        register.setOnAction(event -> navigator.showRegister());
        HBox registerRow = new HBox(question, register);
        registerRow.setAlignment(Pos.CENTER_LEFT);

        VBox form = new VBox(nicField.getRoot(), login, registerRow);
        form.getStyleClass().add("form");
        return form;
    }

    /** Admin form: username, password and a hint with the demo login. */
    private VBox buildAdminForm() {
        Button login = new Button("Log in as admin");
        login.getStyleClass().add("primary-button");
        login.setMaxWidth(Double.MAX_VALUE);
        login.setOnAction(event -> loginAdmin());
        ((TextField) usernameField.getInput()).setOnAction(event -> loginAdmin());
        ((TextField) passwordField.getInput()).setOnAction(event -> loginAdmin());

        Label hint = new Label("Demo login: " + K2703055AdminAuthService.DEMO_USERNAME
                + " / " + K2703055AdminAuthService.DEMO_PASSWORD);
        hint.getStyleClass().add("hint-text");

        VBox form = new VBox(usernameField.getRoot(), passwordField.getRoot(), login, hint);
        form.getStyleClass().add("form");
        return form;
    }

    private void loginCustomer() {
        try {
            K2703055Customer customer = context.getCustomerService().login(nicField.getText());
            context.setCurrentCustomer(customer);
            navigator.showCustomerHome();
        } catch (K2703055ValidationException e) {
            nicField.showError(e.getMessage());
        }
    }

    private void loginAdmin() {
        Map<String, K2703055FormField> fields = Map.of("username", usernameField, "password", passwordField);
        K2703055FormField.clearErrors(fields);
        try {
            context.getAdminAuthService().login(usernameField.getText(), passwordField.getText());
            navigator.showAdminHome();
        } catch (K2703055ValidationException e) {
            K2703055FormField.showErrors(fields, e.getFieldErrors());
        }
    }
}
