package lk.freshmart.ui;

import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import lk.freshmart.model.K2703055Cart;
import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.service.K2703055ProductSearchService;

/**
 * Customer "Shop" screen (report section 2.3): browse by category and search
 * by product name or ID.
 *
 * <p>Typing in the search bar or clicking a category chip re-runs the search
 * straight away, using {@link K2703055ProductSearchService}. Each product is
 * shown as a card with its picture (or the category picture), ID, category,
 * name, price and stock status. "Add to cart" is only enabled for In Stock
 * products (business rule + assumption 4); other products show
 * "Unavailable".</p>
 */
public class K2703055ShopView {

    private static final double CARD_WIDTH = 228;
    private static final double IMAGE_HEIGHT = 140;

    private final K2703055ProductSearchService search;
    private final K2703055Cart cart;
    private final Runnable onCartChanged;
    private final VBox root = new VBox();
    private final TextField searchField = new TextField();
    private final List<Button> chips = new ArrayList<>();
    private final FlowPane grid = new FlowPane();
    private final Label resultLabel = new Label();
    private final Label notice = new Label();
    private K2703055Category selectedCategory;

    /**
     * Builds the screen.
     *
     * @param context       shared services and session (the cart)
     * @param onCartChanged called after an item is added (updates the sidebar badge)
     */
    public K2703055ShopView(K2703055AppContext context, Runnable onCartChanged) {
        this.search = context.getSearchService();
        this.cart = context.getCart();
        this.onCartChanged = onCartChanged;
        root.getStyleClass().addAll("page", "shop-page");

        Label title = new Label("Shop");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Fresh groceries, delivered from tomorrow.");
        subtitle.getStyleClass().add("muted-text");

        searchField.setPromptText("Search by product name or ID (e.g. milk, VEG-001)");
        searchField.getStyleClass().add("search-field");
        searchField.textProperty().addListener((obs, oldText, newText) -> refresh());

        notice.getStyleClass().add("success-text");
        notice.setVisible(false);
        notice.setManaged(false);

        grid.getStyleClass().add("product-grid");
        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("page-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        resultLabel.getStyleClass().add("muted-text");

        root.getChildren().addAll(new VBox(title, subtitle), searchField, buildChips(), notice, resultLabel, scroll);
        selectCategory(chips.get(0), null);
    }

    /**
     * Returns the page node.
     *
     * @return the screen's root node
     */
    public Node getRoot() {
        return root;
    }

    /** One "All" chip plus one chip per category. */
    private HBox buildChips() {
        HBox row = new HBox();
        row.getStyleClass().add("chip-row");
        row.getChildren().add(chip("All", null));
        for (K2703055Category category : K2703055Category.values()) {
            row.getChildren().add(chip(category.getDisplayName(), category));
        }
        return row;
    }

    private Button chip(String text, K2703055Category category) {
        Button chip = new Button(text);
        chip.getStyleClass().add("chip");
        chip.setOnAction(event -> selectCategory(chip, category));
        chips.add(chip);
        return chip;
    }

    private void selectCategory(Button selectedChip, K2703055Category category) {
        for (Button chip : chips) {
            chip.getStyleClass().remove("active");
        }
        selectedChip.getStyleClass().add("active");
        selectedCategory = category;
        refresh();
    }

    /** Runs the search and redraws the product cards. */
    private void refresh() {
        List<K2703055Product> results = search.search(searchField.getText(), selectedCategory);
        grid.getChildren().clear();
        for (K2703055Product product : results) {
            grid.getChildren().add(productCard(product));
        }
        resultLabel.setText(resultText(results.size()));
    }

    private String resultText(int count) {
        String where = selectedCategory == null ? "" : " in " + selectedCategory.getDisplayName();
        String query = searchField.getText() == null ? "" : searchField.getText().trim();
        if (count == 0) {
            return query.isEmpty() ? "No products" + where + " yet."
                    : "No products" + where + " match \"" + query + "\". Try a product name or an exact ID.";
        }
        return count + (count == 1 ? " product" : " products") + where;
    }

    /** Builds one product card. */
    private VBox productCard(K2703055Product product) {
        Region image = K2703055Images.cover(K2703055Images.forProduct(product),
                product.getCategory().getDisplayName(), CARD_WIDTH - 24, IMAGE_HEIGHT, 8);

        Label id = new Label(product.getProductId());
        id.getStyleClass().add("product-id");
        Label category = new Label(product.getCategory().getDisplayName());
        category.getStyleClass().addAll("tag", "tag-category");
        HBox meta = new HBox(id, spacer(), category);
        meta.setAlignment(Pos.CENTER_LEFT);

        Label name = new Label(product.getName());
        name.getStyleClass().add("product-name");
        name.setWrapText(true);

        Label price = new Label(K2703055Money.format(product.getUnitPrice()));
        price.getStyleClass().add("price");
        HBox priceRow = new HBox(price, spacer(), K2703055StockTags.create(product.getStockStatus()));
        priceRow.setAlignment(Pos.CENTER_LEFT);

        Button add = new Button(product.isInStock() ? "Add to cart" : "Unavailable");
        add.getStyleClass().add(product.isInStock() ? "primary-button" : "secondary-button");
        add.setMaxWidth(Double.MAX_VALUE);
        add.setDisable(!product.isInStock());
        add.setOnAction(event -> addToCart(product));

        Region grow = new Region();
        VBox.setVgrow(grow, Priority.ALWAYS);
        VBox card = new VBox(image, meta, name, grow, priceRow, add);
        card.getStyleClass().addAll("card", "product-card");
        card.setPrefWidth(CARD_WIDTH);
        card.setMaxWidth(CARD_WIDTH);
        return card;
    }

    /** Adds one unit; the cart rejects items that are not In Stock or exceed stock. */
    private void addToCart(K2703055Product product) {
        try {
            cart.add(product, 1);
            onCartChanged.run();
            showNotice(product.getName() + " added to your cart (" + cart.getQuantity(product.getProductId())
                    + " in cart).", false);
        } catch (K2703055ValidationException e) {
            showNotice(e.getMessage(), true);
        }
    }

    private void showNotice(String text, boolean error) {
        notice.setText(text);
        notice.getStyleClass().setAll("label", error ? "error-banner" : "success-text");
        notice.setVisible(true);
        notice.setManaged(true);
    }

    private static Region spacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }
}
