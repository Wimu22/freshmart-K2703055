package lk.freshmart.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.model.K2703055StockStatus;
import lk.freshmart.model.K2703055Validation;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.service.K2703055InventoryService;

/**
 * Dialog for updating a product's stock quantity and status.
 *
 * <p>By default the status is worked out from the quantity (assumption 9:
 * 0 = Out of Stock, 1–4 = Low Stock, 5+ = In Stock). Ticking "Set status
 * manually" lets the administrator override it.</p>
 */
public class K2703055StockDialog {

    private final K2703055InventoryService inventory;
    private final K2703055Product product;
    private final Dialog<ButtonType> dialog = new Dialog<>();
    private final K2703055FormField quantityField = K2703055FormField.text("Stock quantity", "e.g. 20");
    private final CheckBox manualBox = new CheckBox("Set status manually");
    private final ComboBox<K2703055StockStatus> statusBox = new ComboBox<>();
    private final K2703055FormField statusField = new K2703055FormField("Stock status", statusBox);
    private boolean saved;

    /**
     * Creates the dialog.
     *
     * @param inventory the service that saves the change
     * @param product   the product whose stock is updated
     * @param owner     a node in the window that opens the dialog
     */
    public K2703055StockDialog(K2703055InventoryService inventory, K2703055Product product, Node owner) {
        this.inventory = inventory;
        this.product = product;

        dialog.setTitle("Update stock");
        dialog.setHeaderText("Update stock: " + product.getProductId() + " · " + product.getName());

        quantityField.setText(String.valueOf(product.getStockQuantity()));
        statusBox.getItems().setAll(K2703055StockStatus.values());
        statusBox.setValue(product.getStockStatus());
        statusBox.disableProperty().bind(manualBox.selectedProperty().not());
        statusBox.valueProperty().addListener((obs, oldValue, newValue) -> statusField.clearError());
        manualBox.getStyleClass().add("fm-check");

        Label rule = new Label("Automatic status: 0 = Out of Stock, 1–"
                + (K2703055StockStatus.LOW_STOCK_THRESHOLD - 1) + " = Low Stock, "
                + K2703055StockStatus.LOW_STOCK_THRESHOLD + "+ = In Stock.");
        rule.getStyleClass().add("hint-text");
        rule.setWrapText(true);
        rule.setMinHeight(Region.USE_PREF_SIZE);

        VBox form = new VBox(quantityField.getRoot(), rule, manualBox, statusField.getRoot());
        form.getStyleClass().addAll("form", "dialog-form");
        dialog.getDialogPane().setContent(form);

        ButtonType saveType = new ButtonType("Update stock", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);
        K2703055Dialogs.style(dialog, owner);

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
     * @return the updated product, or empty if the user cancelled
     */
    public Optional<K2703055Product> showAndWait() {
        dialog.showAndWait();
        return saved ? Optional.of(product) : Optional.empty();
    }

    private boolean trySave() {
        Map<String, K2703055FormField> fields = new LinkedHashMap<>();
        fields.put("stockQuantity", quantityField);
        fields.put("stockStatus", statusField);
        K2703055FormField.clearErrors(fields);
        try {
            int quantity = K2703055Validation.parseQuantity(quantityField.getText(),
                    "stockQuantity", "Stock quantity");
            K2703055StockStatus manualStatus = manualBox.isSelected() ? statusBox.getValue() : null;
            inventory.updateStock(product.getProductId(), quantity, manualStatus);
            saved = true;
            return true;
        } catch (K2703055ValidationException e) {
            K2703055FormField.showErrors(fields, e.getFieldErrors());
            K2703055Dialogs.fitToContent(dialog);
            return false;
        }
    }
}
