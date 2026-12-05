package lk.freshmart.ui;

import java.math.BigDecimal;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import lk.freshmart.decorator.K2703055BillLine;
import lk.freshmart.decorator.K2703055BillLineType;
import lk.freshmart.decorator.K2703055DiscountDecorator;
import lk.freshmart.model.K2703055Cart;
import lk.freshmart.model.K2703055CartItem;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.service.K2703055BillSummary;
import lk.freshmart.service.K2703055Invoice;
import lk.freshmart.service.K2703055InvoiceGenerator;

/**
 * Customer "Cart" screen with a live bill preview (report section 2.6).
 *
 * <p>The left side lists the cart lines (picture, name, category, unit
 * price, a quantity spinner limited to the units in stock, line total and a
 * Remove button). The right side shows the bill from
 * {@code K2703055BillingService}: product total, discount, delivery fee, tax
 * and final payable. Every change to the cart recalculates the bill
 * immediately.</p>
 */
public class K2703055CartView {

    private final K2703055AppContext context;
    private final K2703055Cart cart;
    private final Runnable onCartChanged;
    private final Runnable goToShop;

    private final StackPane root = new StackPane();
    private final VBox itemList = new VBox();
    private final VBox summaryCard = new VBox();
    private final Label subtitle = new Label();
    private final Label notice = new Label();

    /**
     * Builds the screen.
     *
     * @param context       shared services and session
     * @param onCartChanged called whenever the cart changes (updates the sidebar badge)
     * @param goToShop      opens the Shop page (used by the empty-cart button)
     */
    public K2703055CartView(K2703055AppContext context, Runnable onCartChanged, Runnable goToShop) {
        this.context = context;
        this.cart = context.getCart();
        this.onCartChanged = onCartChanged;
        this.goToShop = goToShop;
        onCartChanged.run(); // make sure the sidebar badge matches the cart
        refresh();
    }

    /**
     * Returns the page node.
     *
     * @return the screen's root node
     */
    public Node getRoot() {
        return root;
    }

    /** Rebuilds the page: the empty state, or the item list and bill. */
    private void refresh() {
        Label title = new Label("Your cart");
        title.getStyleClass().add("page-title");
        subtitle.getStyleClass().add("muted-text");
        VBox header = new VBox(title, subtitle);

        VBox page = new VBox();
        page.getStyleClass().add("page");
        if (cart.isEmpty()) {
            subtitle.setText("Nothing here yet.");
            page.getChildren().addAll(header, emptyState());
        } else {
            notice.getStyleClass().setAll("label", "success-text");
            hideNotice();
            itemList.getStyleClass().setAll("cart-list");
            rebuildItems();

            ScrollPane scroll = new ScrollPane(itemList);
            scroll.setFitToWidth(true);
            scroll.getStyleClass().add("page-scroll");
            HBox.setHgrow(scroll, Priority.ALWAYS);

            summaryCard.getStyleClass().setAll("card", "bill-card");
            summaryCard.setMaxHeight(Region.USE_PREF_SIZE); // as tall as its content, not the page
            rebuildSummary();

            HBox body = new HBox(scroll, summaryCard);
            body.getStyleClass().add("cart-body");
            VBox.setVgrow(body, Priority.ALWAYS);
            page.getChildren().addAll(header, notice, body);
        }
        root.getChildren().setAll(page);
    }

    private VBox emptyState() {
        Label heading = new Label("Your cart is empty");
        heading.getStyleClass().add("section-title");
        Label text = new Label("Add In Stock products from the shop and they will appear here.");
        text.getStyleClass().add("muted-text");
        Button shop = new Button("Browse the shop");
        shop.getStyleClass().add("primary-button");
        shop.setOnAction(event -> goToShop.run());
        VBox card = new VBox(heading, text, shop);
        card.getStyleClass().add("card");
        card.setMaxWidth(520);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        return card;
    }

    // ------------------------------------------------------------------ items

    private void rebuildItems() {
        itemList.getChildren().clear();
        for (K2703055CartItem item : cart.getItems()) {
            itemList.getChildren().add(itemRow(item));
        }
        int units = cart.getTotalQuantity();
        subtitle.setText(units + (units == 1 ? " item" : " items") + " · prices include today's rates");
    }

    /** One cart line: picture, details, quantity spinner, line total, remove. */
    private HBox itemRow(K2703055CartItem item) {
        K2703055Product product = item.getProduct();
        Region image = K2703055Images.cover(K2703055Images.forProduct(product),
                product.getCategory().getDisplayName().substring(0, 1), 64, 64, 8);

        Label name = new Label(product.getName());
        name.getStyleClass().add("product-name");
        name.setWrapText(true);
        Label id = new Label(product.getProductId());
        id.getStyleClass().add("product-id");
        id.setMinWidth(Region.USE_PREF_SIZE);
        Label category = new Label(product.getCategory().getDisplayName());
        category.getStyleClass().addAll("tag", "tag-category");
        category.setMinWidth(Region.USE_PREF_SIZE);
        HBox meta = new HBox(8, id, category);
        meta.setAlignment(Pos.CENTER_LEFT);
        Label unitPrice = new Label(K2703055Money.format(product.getUnitPrice()) + " each");
        unitPrice.getStyleClass().add("muted-text");
        Hyperlink remove = new Hyperlink("Remove");
        remove.getStyleClass().add("link");
        remove.setOnAction(event -> {
            cart.remove(product.getProductId());
            onCartChanged.run();
            refresh();
        });

        VBox details = new VBox(4, name, meta, unitPrice, remove);
        if (!product.isInStock()) {
            details.getChildren().add(K2703055StockTags.create(product.getStockStatus(),
                    "No longer in stock – please remove"));
        }
        HBox.setHgrow(details, Priority.ALWAYS);

        Label lineTotal = new Label(K2703055Money.format(item.getLineTotal()));
        lineTotal.getStyleClass().addAll("price", "line-total");
        lineTotal.setMinWidth(Region.USE_PREF_SIZE);

        Spinner<Integer> quantity = quantitySpinner(item, lineTotal);

        HBox row = new HBox(image, details, quantity, lineTotal);
        row.getStyleClass().addAll("card", "cart-row");
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** Spinner from 1 to the units in stock (assumption 10). */
    private Spinner<Integer> quantitySpinner(K2703055CartItem item, Label lineTotal) {
        int max = Math.max(item.getQuantity(), Math.max(1, item.getProduct().getStockQuantity()));
        Spinner<Integer> spinner = new Spinner<>(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, max, item.getQuantity()));
        spinner.getStyleClass().add("qty-spinner");
        spinner.setPrefWidth(96);
        spinner.setMinWidth(Region.USE_PREF_SIZE);
        spinner.valueProperty().addListener((obs, oldValue, newValue) -> {
            try {
                cart.setQuantity(item.getProduct().getProductId(), newValue);
                lineTotal.setText(K2703055Money.format(item.getLineTotal()));
                hideNotice();
            } catch (K2703055ValidationException e) {
                spinner.getValueFactory().setValue(oldValue);
                showNotice(e.getMessage(), true);
            }
            rebuildSummaryAndBadge();
        });
        return spinner;
    }

    // ------------------------------------------------------------------ bill

    private void rebuildSummaryAndBadge() {
        int units = cart.getTotalQuantity();
        subtitle.setText(units + (units == 1 ? " item" : " items") + " · prices include today's rates");
        onCartChanged.run();
        rebuildSummary();
    }

    /** Recalculates the bill with the billing service and redraws the panel. */
    private void rebuildSummary() {
        K2703055BillSummary bill = context.getBillingService().calculate(cart.toOrderItems());

        Label title = new Label("Bill summary");
        title.getStyleClass().add("section-title");

        VBox rows = new VBox(8,
                amountRow("Product total", bill.getProductTotal(), false),
                amountRow("Discount", bill.getDiscount().negate(), false),
                detailLines(bill, K2703055BillLineType.DISCOUNT),
                discountHint(bill),
                amountRow("Delivery fee", bill.getDeliveryFee(), false),
                detailLines(bill, K2703055BillLineType.DELIVERY_FEE),
                amountRow("Tax", bill.getTax(), false),
                detailLines(bill, K2703055BillLineType.TAX));

        HBox total = amountRow("Final payable", bill.getFinalPayable(), true);

        Button checkout = new Button("Proceed to checkout");
        checkout.getStyleClass().add("primary-button");
        checkout.setMaxWidth(Double.MAX_VALUE);
        checkout.setOnAction(event -> showNotice(
                "Checkout (delivery date and time slot) is coming tomorrow.", false));

        Button invoice = new Button("Preview invoice");
        invoice.getStyleClass().add("secondary-button");
        invoice.setMaxWidth(Double.MAX_VALUE);
        invoice.setOnAction(event -> previewInvoice());

        summaryCard.getChildren().setAll(title, rows, new Separator(), total);
        if (!bill.meetsMinimumOrderValue()) {
            summaryCard.getChildren().add(minimumNotice(bill));
        }
        summaryCard.getChildren().addAll(checkout, invoice);
    }

    /** Opens the invoice preview for the current cart. */
    private void previewInvoice() {
        K2703055InvoiceGenerator generator = context.getInvoiceGenerator();
        K2703055Invoice invoice = generator.generate("PREVIEW", context.getCurrentCustomer(), cart.toOrderItems());
        new K2703055InvoiceView(invoice, generator, root.getScene().getWindow()).show();
    }

    private static HBox amountRow(String label, BigDecimal amount, boolean emphasised) {
        Label name = new Label(label);
        Label value = new Label(signedMoney(amount));
        name.getStyleClass().add(emphasised ? "bill-total-label" : "bill-label");
        value.getStyleClass().add(emphasised ? "bill-total-value" : "bill-value");
        // The label takes the free space and wraps; the amount is never cut off.
        name.setWrapText(true);
        name.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(name, Priority.ALWAYS);
        value.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = new HBox(12, name, value);
        row.setAlignment(Pos.BASELINE_LEFT);
        return row;
    }

    /** Small grey lines under a heading, e.g. "Discount – Dairy (8%)". */
    private static VBox detailLines(K2703055BillSummary bill, K2703055BillLineType type) {
        VBox box = new VBox(2);
        for (K2703055BillLine line : bill.getBreakdown()) {
            boolean show = line.getType() == type && line.getAmount().signum() != 0;
            if (show) {
                HBox row = amountRow(line.getLabel(), line.getAmount(), false);
                row.getStyleClass().add("bill-detail");
                box.getChildren().add(row);
            }
        }
        box.setManaged(!box.getChildren().isEmpty());
        box.setVisible(!box.getChildren().isEmpty());
        return box;
    }

    private static Label discountHint(K2703055BillSummary bill) {
        Label hint = new Label();
        hint.getStyleClass().add("hint-text");
        hint.setWrapText(true);
        String threshold = K2703055Money.format(K2703055DiscountDecorator.DISCOUNT_THRESHOLD);
        if (bill.isDiscountApplied()) {
            hint.setText("Category discounts applied (product total above " + threshold + ").");
        } else {
            // The total must be strictly above the threshold, so one cent more is needed.
            BigDecimal toGo = K2703055DiscountDecorator.DISCOUNT_THRESHOLD.add(new BigDecimal("0.01"))
                    .subtract(bill.getProductTotal());
            hint.setText("Spend over " + threshold + " to get category discounts ("
                    + K2703055Money.format(toGo) + " more).");
        }
        return hint;
    }

    private static Label minimumNotice(K2703055BillSummary bill) {
        Label notice = new Label("Minimum order for these categories is "
                + K2703055Money.format(bill.getMinimumOrderValue()) + ". Add "
                + K2703055Money.format(bill.getAmountBelowMinimum()) + " more to check out.");
        notice.getStyleClass().add("info-box");
        notice.setWrapText(true);
        notice.setMinHeight(Region.USE_PREF_SIZE);
        return notice;
    }

    private static String signedMoney(BigDecimal amount) {
        return amount.signum() < 0 ? "- " + K2703055Money.format(amount.negate()) : K2703055Money.format(amount);
    }

    private void showNotice(String text, boolean error) {
        notice.setText(text);
        notice.getStyleClass().setAll("label", error ? "error-banner" : "success-text");
        notice.setVisible(true);
        notice.setManaged(true);
    }

    private void hideNotice() {
        notice.setVisible(false);
        notice.setManaged(false);
    }
}
