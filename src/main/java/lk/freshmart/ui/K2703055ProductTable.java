package lk.freshmart.ui;

import java.util.function.Function;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.model.K2703055StockStatus;

/**
 * Builds the product table used on the admin Products and Inventory screens:
 * ID, name, category, unit price, quantity and stock status (as a coloured
 * tag).
 *
 * <p>The products are plain Java objects (not JavaFX properties), so after a
 * product is changed the screen calls {@code table.refresh()} to redraw it.</p>
 */
public final class K2703055ProductTable {

    private K2703055ProductTable() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Creates an empty product table.
     *
     * @param showCategory whether to include the Category column
     * @return the table
     */
    public static TableView<K2703055Product> create(boolean showCategory) {
        TableView<K2703055Product> table = new TableView<>();
        table.getStyleClass().add("fm-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No products to show."));

        table.getColumns().add(textColumn("Product ID", 110, K2703055Product::getProductId));
        table.getColumns().add(textColumn("Name", 240, K2703055Product::getName));
        if (showCategory) {
            table.getColumns().add(textColumn("Category", 170, p -> p.getCategory().getDisplayName()));
        }
        TableColumn<K2703055Product, String> price =
                textColumn("Unit price", 130, p -> K2703055Money.format(p.getUnitPrice()));
        price.getStyleClass().add("align-right");
        table.getColumns().add(price);
        TableColumn<K2703055Product, String> quantity =
                textColumn("Quantity", 90, p -> String.valueOf(p.getStockQuantity()));
        quantity.getStyleClass().add("align-right");
        table.getColumns().add(quantity);
        table.getColumns().add(statusColumn());
        return table;
    }

    private static TableColumn<K2703055Product, String> textColumn(
            String title, double width, Function<K2703055Product, String> value) {
        TableColumn<K2703055Product, String> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return column;
    }

    /** Stock status column that shows a coloured tag instead of plain text. */
    private static TableColumn<K2703055Product, K2703055StockStatus> statusColumn() {
        TableColumn<K2703055Product, K2703055StockStatus> column = new TableColumn<>("Stock status");
        column.setPrefWidth(140);
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getStockStatus()));
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(K2703055StockStatus status, boolean empty) {
                super.updateItem(status, empty);
                setText(null);
                setGraphic(empty || status == null ? null : K2703055StockTags.create(status));
            }
        });
        return column;
    }
}
