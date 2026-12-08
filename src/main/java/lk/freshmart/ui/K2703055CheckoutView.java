package lk.freshmart.ui;

import java.time.LocalDate;
import java.util.Map;
import java.util.StringJoiner;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.util.StringConverter;
import lk.freshmart.builder.K2703055OrderBuilder;
import lk.freshmart.model.K2703055Cart;
import lk.freshmart.model.K2703055CartItem;
import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.model.K2703055Order;
import lk.freshmart.model.K2703055TimeSlot;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.service.K2703055InvoiceGenerator;
import lk.freshmart.service.K2703055OrderService;
import lk.freshmart.state.K2703055OrderTransitionException;

/**
 * Customer "Checkout" screen (report section 2.4), opened from the Cart.
 *
 * <ul>
 *   <li>a date picker where only tomorrow up to 14 days ahead can be picked
 *       (assumption 8);</li>
 *   <li>one button per delivery time slot (assumption 7);</li>
 *   <li>the final bill (Strategy + Decorator) and "Place order".</li>
 * </ul>
 * <p>"Place order" goes through {@code K2703055OrderService}, whose BUILDER
 * checks every order rule. Date and slot errors appear under those fields;
 * any other broken rule (stock, minimum order value...) is listed in a
 * banner at the top. On success the cart is emptied, a confirmation is shown
 * and the invoice window opens.</p>
 */
public class K2703055CheckoutView {

    private final K2703055AppContext context;
    private final K2703055Cart cart;
    private final Runnable onCartChanged;
    private final Runnable backToCart;
    private final Runnable goToOrders;
    private final Runnable goToShop;

    private final StackPane root = new StackPane();
    private final DatePicker datePicker = new DatePicker();
    private final K2703055FormField dateField = new K2703055FormField("Delivery date", datePicker);
    private final ToggleGroup slotGroup = new ToggleGroup();
    private final Label slotError = new Label();
    private final Label errorBanner = new Label();

    /**
     * Builds the screen.
     *
     * @param context       shared services and session
     * @param onCartChanged called after the order is placed (cart badge)
     * @param backToCart    opens the Cart page
     * @param goToOrders    opens My orders
     * @param goToShop      opens the Shop
     */
    public K2703055CheckoutView(K2703055AppContext context, Runnable onCartChanged, Runnable backToCart,
                                Runnable goToOrders, Runnable goToShop) {
        this.context = context;
        this.cart = context.getCart();
        this.onCartChanged = onCartChanged;
        this.backToCart = backToCart;
        this.goToOrders = goToOrders;
        this.goToShop = goToShop;
        root.getChildren().setAll(buildForm());
    }

    /**
     * Returns the page node.
     *
     * @return the screen's root node
     */
    public Node getRoot() {
        return root;
    }

    // ------------------------------------------------------------------ form

    private Node buildForm() {
        Hyperlink back = new Hyperlink("← Back to cart");
        back.getStyleClass().add("link");
        back.setOnAction(event -> backToCart.run());
        Label title = new Label("Checkout");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Choose when you would like your order delivered.");
        subtitle.getStyleClass().add("muted-text");
        VBox header = new VBox(back, title, subtitle);

        errorBanner.getStyleClass().add("error-banner");
        errorBanner.setWrapText(true);
        errorBanner.setMinHeight(Region.USE_PREF_SIZE);
        hide(errorBanner);

        VBox left = new VBox(20, deliveryCard(), itemsCard());
        left.getStyleClass().add("checkout-left");
        ScrollPane scroll = new ScrollPane(left);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("page-scroll");
        HBox.setHgrow(scroll, Priority.ALWAYS);

        HBox body = new HBox(scroll, billCard());
        body.getStyleClass().add("cart-body");
        VBox.setVgrow(body, Priority.ALWAYS);

        VBox page = new VBox(header, errorBanner, body);
        page.getStyleClass().add("page");
        return page;
    }

    /** Delivery address, date picker and time-slot buttons. */
    private VBox deliveryCard() {
        Label title = new Label("Delivery");
        title.getStyleClass().add("section-title");
        K2703055Customer customer = context.getCurrentCustomer();
        Label address = new Label("To " + customer.getFullName() + ", " + customer.getDeliveryAddress());
        address.getStyleClass().add("muted-text");
        address.setWrapText(true);

        LocalDate today = LocalDate.now();
        LocalDate earliest = K2703055OrderBuilder.earliestDeliveryDate(today);
        LocalDate latest = K2703055OrderBuilder.latestDeliveryDate(today);
        datePicker.setEditable(false);           // dates can only be picked, not typed
        datePicker.setPromptText("Choose a date");
        datePicker.setMaxWidth(280);
        datePicker.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : date.format(K2703055InvoiceGenerator.DELIVERY_DATE_FORMAT);
            }

            @Override
            public LocalDate fromString(String text) {
                return datePicker.getValue(); // the field is not editable, so text is never typed in
            }
        });
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(earliest) || date.isAfter(latest));
            }
        });
        datePicker.valueProperty().addListener((obs, oldDate, newDate) -> dateField.clearError());
        Label dateHint = new Label("From tomorrow (" + earliest.format(K2703055InvoiceGenerator.DELIVERY_DATE_FORMAT)
                + ") up to " + K2703055OrderBuilder.MAX_DAYS_AHEAD + " days ahead ("
                + latest.format(K2703055InvoiceGenerator.DELIVERY_DATE_FORMAT) + "). No same-day delivery.");
        dateHint.getStyleClass().add("hint-text");
        dateHint.setWrapText(true);

        Label slotLabel = new Label("Time slot");
        slotLabel.getStyleClass().add("field-label");
        HBox slots = new HBox();
        slots.getStyleClass().add("segmented");
        slots.setMaxWidth(520);
        for (K2703055TimeSlot slot : K2703055TimeSlot.values()) {
            ToggleButton button = new ToggleButton(slot.getDisplayName() + "\n" + slot.getHoursText());
            button.getStyleClass().addAll("segment", "slot-button");
            button.setTextAlignment(TextAlignment.CENTER);
            button.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
            button.setUserData(slot);
            button.setToggleGroup(slotGroup);
            slots.getChildren().add(button);
        }
        slotGroup.selectedToggleProperty().addListener((obs, oldSlot, newSlot) -> hide(slotError));
        slotError.getStyleClass().add("error-text");
        hide(slotError);
        VBox slotField = new VBox(slotLabel, slots, slotError);
        slotField.getStyleClass().add("form-field");

        VBox card = new VBox(title, address, dateField.getRoot(), dateHint, slotField);
        card.getStyleClass().add("card");
        return card;
    }

    /** A short list of what is being ordered. */
    private VBox itemsCard() {
        Label title = new Label("Items (" + cart.getTotalQuantity() + ")");
        title.getStyleClass().add("section-title");
        VBox card = new VBox(title);
        card.getStyleClass().add("card");
        for (K2703055CartItem item : cart.getItems()) {
            Label name = new Label(item.getProduct().getName() + "  ×" + item.getQuantity());
            name.setWrapText(true);
            name.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(name, Priority.ALWAYS);
            Label total = new Label(K2703055Money.format(item.getLineTotal()));
            total.getStyleClass().add("bill-value");
            total.setMinWidth(Region.USE_PREF_SIZE);
            HBox row = new HBox(12, name, total);
            row.setAlignment(Pos.BASELINE_LEFT);
            card.getChildren().add(row);
        }
        return card;
    }

    /** The final bill and the "Place order" button. */
    private VBox billCard() {
        Label title = new Label("Order summary");
        title.getStyleClass().add("section-title");
        Button place = new Button("Place order");
        place.getStyleClass().add("primary-button");
        place.setMaxWidth(Double.MAX_VALUE);
        place.setDefaultButton(true);
        place.setOnAction(event -> placeOrder());
        Label note = new Label("Pay on delivery. You can cancel until the order is out for delivery.");
        note.getStyleClass().add("hint-text");
        note.setWrapText(true);

        VBox card = new VBox(title,
                K2703055BillPanel.create(context.getBillingService().calculate(cart.toOrderItems())),
                place, note);
        card.getStyleClass().addAll("card", "bill-card");
        card.setMaxHeight(Region.USE_PREF_SIZE);
        return card;
    }

    // ------------------------------------------------------------------ actions

    private void placeOrder() {
        dateField.clearError();
        hide(slotError);
        hide(errorBanner);
        K2703055OrderService orders = context.getOrderService();
        K2703055TimeSlot slot = slotGroup.getSelectedToggle() == null
                ? null : (K2703055TimeSlot) slotGroup.getSelectedToggle().getUserData();
        try {
            K2703055Order order = orders.placeOrder(context.getCurrentCustomer(), cart, datePicker.getValue(), slot);
            onCartChanged.run();
            showConfirmation(order);
            openInvoice(order);
        } catch (K2703055ValidationException e) {
            showErrors(e.getFieldErrors());
        } catch (K2703055OrderTransitionException e) {
            showBanner(e.getMessage());
        }
    }

    /** Date and slot errors go under their fields; every other rule goes in the banner. */
    private void showErrors(Map<String, String> errors) {
        StringJoiner others = new StringJoiner("\n");
        for (Map.Entry<String, String> error : errors.entrySet()) {
            if (error.getKey().equals("deliveryDate")) {
                dateField.showError(error.getValue());
            } else if (error.getKey().equals("timeSlot")) {
                slotError.setText(error.getValue());
                show(slotError);
            } else {
                others.add("•  " + error.getValue());
            }
        }
        if (others.length() > 0) {
            showBanner("Your order cannot be placed yet:\n" + others);
        }
    }

    private void showBanner(String text) {
        errorBanner.setText(text);
        show(errorBanner);
    }

    private void openInvoice(K2703055Order order) {
        K2703055InvoiceGenerator generator = context.getInvoiceGenerator();
        new K2703055InvoiceView(context.getOrderService().getInvoice(order.getOrderId()), generator,
                root.getScene().getWindow()).show();
    }

    /** Replaces the form with an "order placed" card. */
    private void showConfirmation(K2703055Order order) {
        Label tick = new Label("✓");
        tick.getStyleClass().add("confirm-tick");
        Label title = new Label("Order " + order.getOrderId() + " placed");
        title.getStyleClass().add("page-title");
        Label details = new Label("Delivery on "
                + order.getDeliveryDate().format(K2703055InvoiceGenerator.DELIVERY_DATE_FORMAT) + ", "
                + order.getTimeSlot().getLabel() + ". Amount payable: "
                + K2703055Money.format(context.getOrderService().getFinalPayable(order.getOrderId())) + ".");
        details.setWrapText(true);
        Label next = new Label("We will notify you each time the status changes. Your invoice has opened in a"
                + " new window.");
        next.getStyleClass().add("muted-text");
        next.setWrapText(true);

        Button orders = new Button("Go to my orders");
        orders.getStyleClass().add("primary-button");
        orders.setOnAction(event -> goToOrders.run());
        Button invoice = new Button("View invoice");
        invoice.getStyleClass().add("secondary-button");
        invoice.setOnAction(event -> openInvoice(order));
        Button shop = new Button("Continue shopping");
        shop.getStyleClass().add("secondary-button");
        shop.setOnAction(event -> goToShop.run());
        HBox buttons = new HBox(10, orders, invoice, shop);

        VBox card = new VBox(tick, title, details, next, buttons);
        card.getStyleClass().addAll("card", "confirm-card");
        card.setMaxWidth(620);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        VBox page = new VBox(card);
        page.getStyleClass().add("page");
        root.getChildren().setAll(page);
    }

    private static void show(Node node) {
        node.setVisible(true);
        node.setManaged(true);
    }

    private static void hide(Node node) {
        node.setVisible(false);
        node.setManaged(false);
    }
}
