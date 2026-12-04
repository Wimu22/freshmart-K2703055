package lk.freshmart.ui;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.model.K2703055Validation;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.service.K2703055InventoryService;

/**
 * Dialog for adding a new product or editing an existing one.
 *
 * <p>When "Save" is pressed the input is checked; if anything is wrong the
 * dialog stays open and shows each message under its field. The dialog only
 * closes after the inventory service has saved the product successfully.</p>
 *
 * <p>In edit mode the product ID cannot be changed (it identifies the
 * product), and the stock quantity is changed with the separate "Update
 * stock" dialog.</p>
 */
public class K2703055ProductDialog {

    private final K2703055InventoryService inventory;
    private final K2703055Product existing;
    private final Dialog<ButtonType> dialog = new Dialog<>();
    private final Map<String, K2703055FormField> fields = new LinkedHashMap<>();
    private final ComboBox<K2703055Category> categoryBox = new ComboBox<>();
    private K2703055Product saved;

    /**
     * Creates the dialog.
     *
     * @param inventory the service that saves the product
     * @param existing  the product to edit, or null to add a new one
     * @param owner     a node in the window that opens the dialog
     */
    public K2703055ProductDialog(K2703055InventoryService inventory, K2703055Product existing, Node owner) {
        this.inventory = inventory;
        this.existing = existing;
        boolean adding = existing == null;

        dialog.setTitle(adding ? "Add product" : "Edit product");
        dialog.setHeaderText(adding ? "Add a new product" : "Edit " + existing.getProductId());

        categoryBox.getItems().setAll(K2703055Category.values());
        fields.put("productId", K2703055FormField.text("Product ID", "e.g. VEG-004"));
        fields.put("name", K2703055FormField.text("Product name", "e.g. Pumpkin 1kg"));
        fields.put("category", new K2703055FormField("Category", categoryBox));
        fields.put("unitPrice", K2703055FormField.text("Unit price (LKR)", "e.g. 450.00"));
        if (adding) {
            fields.put("stockQuantity", K2703055FormField.text("Stock quantity", "e.g. 20"));
        } else {
            fillFrom(existing);
        }
        categoryBox.valueProperty().addListener((obs, oldValue, newValue) -> fields.get("category").clearError());

        VBox form = new VBox();
        form.getStyleClass().addAll("form", "dialog-form");
        fields.values().forEach(field -> form.getChildren().add(field.getRoot()));
        dialog.getDialogPane().setContent(form);

        ButtonType saveType = new ButtonType(adding ? "Add product" : "Save changes", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);
        K2703055Dialogs.style(dialog, owner);

        // Keep the dialog open while there are errors.
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveType);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            if (!trySave()) {
                event.consume();
            }
        });
    }

    /**
     * Shows the dialog and waits until it is closed.
     *
     * @return the added or updated product, or empty if the user cancelled
     */
    public Optional<K2703055Product> showAndWait() {
        dialog.showAndWait();
        return Optional.ofNullable(saved);
    }

    private void fillFrom(K2703055Product product) {
        fields.get("productId").setText(product.getProductId());
        ((TextField) fields.get("productId").getInput()).setEditable(false);
        fields.get("productId").getInput().getStyleClass().add("read-only");
        fields.get("name").setText(product.getName());
        categoryBox.setValue(product.getCategory());
        fields.get("unitPrice").setText(product.getUnitPrice().toPlainString());
    }

    /**
     * Checks the input and saves through the service.
     *
     * @return true if the product was saved (the dialog may close)
     */
    private boolean trySave() {
        K2703055FormField.clearErrors(fields);
        Map<String, String> errors = new LinkedHashMap<>();
        BigDecimal price = parsePrice(errors);
        Integer quantity = existing == null ? parseQuantity(errors) : null;

        if (!errors.isEmpty()) {
            // The numbers could not be read; also point out other empty fields now.
            addBasicErrors(errors);
            K2703055FormField.showErrors(fields, errors);
            K2703055Dialogs.fitToContent(dialog);
            return false;
        }
        try {
            String name = fields.get("name").getText();
            if (existing == null) {
                saved = inventory.addProduct(fields.get("productId").getText(), name,
                        categoryBox.getValue(), price, quantity);
            } else {
                saved = inventory.updateProduct(existing.getProductId(), name, categoryBox.getValue(), price);
            }
            return true;
        } catch (K2703055ValidationException e) {
            K2703055FormField.showErrors(fields, e.getFieldErrors());
            K2703055Dialogs.fitToContent(dialog);
            return false;
        }
    }

    private BigDecimal parsePrice(Map<String, String> errors) {
        try {
            return K2703055Validation.parsePrice(fields.get("unitPrice").getText(), "unitPrice");
        } catch (K2703055ValidationException e) {
            errors.putAll(e.getFieldErrors());
            return null;
        }
    }

    private Integer parseQuantity(Map<String, String> errors) {
        try {
            return K2703055Validation.parseQuantity(fields.get("stockQuantity").getText(),
                    "stockQuantity", "Stock quantity");
        } catch (K2703055ValidationException e) {
            errors.putAll(e.getFieldErrors());
            return null;
        }
    }

    /** Adds "required"/format errors for the text fields, using the shared rules. */
    private void addBasicErrors(Map<String, String> errors) {
        if (existing == null) {
            putIfError(errors, "productId", inventory.checkNewProductId(fields.get("productId").getText()));
        }
        putIfError(errors, "name", K2703055Validation.requiredError(fields.get("name").getText(), "Product name"));
        if (categoryBox.getValue() == null) {
            errors.put("category", "Please choose a category.");
        }
    }

    private static void putIfError(Map<String, String> errors, String field, String error) {
        if (error != null) {
            errors.put(field, error);
        }
    }
}
