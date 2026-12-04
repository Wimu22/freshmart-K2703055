package lk.freshmart.ui;

import java.util.Optional;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.service.K2703055InventoryService;

/**
 * Admin "Products" screen (report section 2.1): a table of every product with
 * Add, Edit, Update stock and Remove actions.
 *
 * <p>Edit, Update stock and Remove work on the selected row (double-click a
 * row to edit it). Remove always asks for confirmation first. After every
 * change a short confirmation message is shown above the table.</p>
 */
public class K2703055AdminProductsView {

    private final K2703055InventoryService inventory;
    private final VBox root = new VBox();
    private final TableView<K2703055Product> table = K2703055ProductTable.create(true);
    private final Label countLabel = new Label();
    private final Label message = new Label();

    /**
     * Builds the screen.
     *
     * @param context shared services
     */
    public K2703055AdminProductsView(K2703055AppContext context) {
        this.inventory = context.getInventoryService();
        root.getStyleClass().add("page");

        Button add = new Button("Add product");
        add.getStyleClass().add("primary-button");
        add.setOnAction(event -> addProduct());

        Button edit = secondaryButton("Edit", this::editSelected);
        Button stock = secondaryButton("Update stock", this::updateStockOfSelected);
        Button remove = secondaryButton("Remove", this::removeSelected);
        for (Button button : new Button[] {edit, stock, remove}) {
            button.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        }

        HBox header = new HBox(titleBlock(), spacer(), edit, stock, remove, add);
        header.getStyleClass().add("page-header");
        header.setAlignment(Pos.CENTER_LEFT);

        message.getStyleClass().add("success-text");
        hideMessage();

        table.setRowFactory(tv -> {
            TableRow<K2703055Product> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    editSelected();
                }
            });
            return row;
        });
        VBox.setVgrow(table, Priority.ALWAYS);

        root.getChildren().addAll(header, message, table);
        reload();
    }

    /**
     * Returns the page node.
     *
     * @return the screen's root node
     */
    public Node getRoot() {
        return root;
    }

    private VBox titleBlock() {
        Label title = new Label("Products");
        title.getStyleClass().add("page-title");
        countLabel.getStyleClass().add("muted-text");
        return new VBox(title, countLabel);
    }

    private void addProduct() {
        Optional<K2703055Product> added = new K2703055ProductDialog(inventory, null, root).showAndWait();
        added.ifPresent(product -> {
            reload();
            table.getSelectionModel().select(product);
            table.scrollTo(product);
            showMessage(product.getProductId() + " · " + product.getName() + " was added.");
        });
    }

    private void editSelected() {
        K2703055Product selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        new K2703055ProductDialog(inventory, selected, root).showAndWait().ifPresent(product -> {
            table.refresh();
            showMessage(product.getProductId() + " was updated.");
        });
    }

    private void updateStockOfSelected() {
        K2703055Product selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        new K2703055StockDialog(inventory, selected, root).showAndWait().ifPresent(product -> {
            table.refresh();
            showMessage("Stock for " + product.getProductId() + " is now " + product.getStockQuantity()
                    + " (" + product.getStockStatus().getDisplayName() + ").");
        });
    }

    private void removeSelected() {
        K2703055Product selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        boolean confirmed = K2703055Dialogs.confirm(root, "Remove product?",
                "Remove " + selected.getProductId() + " · " + selected.getName()
                        + " from the catalogue? This cannot be undone.", "Remove");
        if (!confirmed) {
            return;
        }
        try {
            inventory.removeProduct(selected.getProductId());
            reload();
            showMessage(selected.getProductId() + " · " + selected.getName() + " was removed.");
        } catch (K2703055ValidationException e) {
            showMessage(e.getMessage());
        }
    }

    private void reload() {
        table.getItems().setAll(inventory.getAllProducts());
        int count = table.getItems().size();
        countLabel.setText(count + (count == 1 ? " product" : " products") + " in the catalogue");
    }

    private void showMessage(String text) {
        message.setText(text);
        message.setVisible(true);
        message.setManaged(true);
    }

    private void hideMessage() {
        message.setVisible(false);
        message.setManaged(false);
    }

    private static Button secondaryButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("secondary-button");
        button.setOnAction(event -> action.run());
        return button;
    }

    private static Region spacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }
}
