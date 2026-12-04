package lk.freshmart.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.model.K2703055StockStatus;

/**
 * Admin "Inventory by category" screen (report section 2.1).
 *
 * <p>A row of summary cards, one per category plus "All products", shows how
 * many products each category has and how many are In Stock, Low Stock and
 * Out of Stock (as coloured tags). Clicking a card filters the table below
 * to that category.</p>
 */
public class K2703055InventoryView {

    private final Map<K2703055Category, List<K2703055Product>> inventory;
    private final VBox root = new VBox();
    private final TableView<K2703055Product> table = K2703055ProductTable.create(true);
    private final Label tableTitle = new Label();
    private final List<VBox> cards = new ArrayList<>();

    /**
     * Builds the screen from the current inventory.
     *
     * @param context shared services
     */
    public K2703055InventoryView(K2703055AppContext context) {
        this.inventory = context.getInventoryService().getInventoryByCategory();
        root.getStyleClass().add("page");

        Label title = new Label("Inventory by category");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Stock levels for every category. Click a card to filter the table.");
        subtitle.getStyleClass().add("muted-text");

        HBox cardRow = new HBox();
        cardRow.getStyleClass().add("summary-row");
        VBox allCard = summaryCard("All products", allProducts(), null);
        cardRow.getChildren().add(allCard);
        for (Map.Entry<K2703055Category, List<K2703055Product>> entry : inventory.entrySet()) {
            cardRow.getChildren().add(summaryCard(entry.getKey().getDisplayName(), entry.getValue(), entry.getKey()));
        }

        tableTitle.getStyleClass().add("section-title");
        VBox.setVgrow(table, Priority.ALWAYS);

        root.getChildren().addAll(new VBox(title, subtitle), cardRow, tableTitle, table);
        select(allCard, null);
    }

    /**
     * Returns the page node.
     *
     * @return the screen's root node
     */
    public Node getRoot() {
        return root;
    }

    /** Builds one clickable card: name, product count and status counts. */
    private VBox summaryCard(String name, List<K2703055Product> products, K2703055Category category) {
        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("summary-name");
        Label count = new Label(String.valueOf(products.size()));
        count.getStyleClass().add("summary-count");
        Label unit = new Label(products.size() == 1 ? "product" : "products");
        unit.getStyleClass().add("muted-text");

        HBox tags = new HBox(
                K2703055StockTags.create(K2703055StockStatus.IN_STOCK,
                        "In " + countWithStatus(products, K2703055StockStatus.IN_STOCK)),
                K2703055StockTags.create(K2703055StockStatus.LOW_STOCK,
                        "Low " + countWithStatus(products, K2703055StockStatus.LOW_STOCK)),
                K2703055StockTags.create(K2703055StockStatus.OUT_OF_STOCK,
                        "Out " + countWithStatus(products, K2703055StockStatus.OUT_OF_STOCK)));
        tags.getStyleClass().add("tag-row");

        HBox countRow = new HBox(6, count, unit);
        countRow.setAlignment(Pos.BASELINE_LEFT);
        VBox card = new VBox(nameLabel, countRow, tags);
        card.getStyleClass().addAll("card", "summary-card");
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setOnMouseClicked(event -> select(card, category));
        cards.add(card);
        return card;
    }

    /** Highlights a card and shows its products in the table. */
    private void select(VBox card, K2703055Category category) {
        for (VBox other : cards) {
            other.getStyleClass().remove("active");
        }
        card.getStyleClass().add("active");
        if (category == null) {
            table.getItems().setAll(allProducts());
            tableTitle.setText("All products");
        } else {
            table.getItems().setAll(inventory.get(category));
            tableTitle.setText(category.getDisplayName());
        }
    }

    private List<K2703055Product> allProducts() {
        List<K2703055Product> all = new ArrayList<>();
        inventory.values().forEach(all::addAll);
        return all;
    }

    private static long countWithStatus(List<K2703055Product> products, K2703055StockStatus status) {
        return products.stream().filter(p -> p.getStockStatus() == status).count();
    }
}
