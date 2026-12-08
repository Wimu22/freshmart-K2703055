package lk.freshmart.ui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.model.K2703055Order;
import lk.freshmart.model.K2703055OrderItem;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.service.K2703055InvoiceGenerator;
import lk.freshmart.service.K2703055OrderService;
import lk.freshmart.state.K2703055OrderStatus;
import lk.freshmart.state.K2703055OrderTransitionException;

/**
 * Customer "My orders" screen (report section 2.5).
 *
 * <p>One card per order, newest first: order ID, status tag, placed time,
 * delivery date and slot, total, and a status timeline (Placed → Confirmed →
 * Out for Delivery → Delivered, or ending in Cancelled). "View invoice"
 * reopens the invoice. "Cancel order" is only enabled while the order's
 * STATE allows it (Placed or Confirmed) and asks for confirmation first.</p>
 */
public class K2703055MyOrdersView {

    /** The normal path shown on the timeline (assumption 6). */
    private static final List<K2703055OrderStatus> PATH = List.of(K2703055OrderStatus.PLACED,
            K2703055OrderStatus.CONFIRMED, K2703055OrderStatus.OUT_FOR_DELIVERY, K2703055OrderStatus.DELIVERED);

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd MMM, HH:mm");

    private final K2703055AppContext context;
    private final K2703055OrderService orders;
    private final Runnable goToShop;
    private final StackPane root = new StackPane();
    private final Label notice = new Label();

    /**
     * Builds the screen.
     *
     * @param context  shared services and session
     * @param goToShop opens the Shop (used when there are no orders yet)
     */
    public K2703055MyOrdersView(K2703055AppContext context, Runnable goToShop) {
        this.context = context;
        this.orders = context.getOrderService();
        this.goToShop = goToShop;
        notice.setWrapText(true);
        notice.setMinHeight(Region.USE_PREF_SIZE);
        hideNotice();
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

    private void refresh() {
        List<K2703055Order> history = orders.getOrderHistory(context.getCurrentCustomer().getNic());

        Label title = new Label("My orders");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label(history.isEmpty() ? "You have not placed any orders yet."
                : history.size() + (history.size() == 1 ? " order" : " orders") + " · newest first");
        subtitle.getStyleClass().add("muted-text");

        VBox page = new VBox(new VBox(title, subtitle), notice);
        page.getStyleClass().add("page");
        if (history.isEmpty()) {
            page.getChildren().add(emptyState());
        } else {
            VBox list = new VBox();
            list.getStyleClass().add("cart-list");
            for (K2703055Order order : history) {
                list.getChildren().add(orderCard(order));
            }
            ScrollPane scroll = new ScrollPane(list);
            scroll.setFitToWidth(true);
            scroll.getStyleClass().add("page-scroll");
            VBox.setVgrow(scroll, Priority.ALWAYS);
            page.getChildren().add(scroll);
        }
        root.getChildren().setAll(page);
    }

    private VBox emptyState() {
        Label heading = new Label("No orders yet");
        heading.getStyleClass().add("section-title");
        Label text = new Label("Fill your cart in the shop and check out – your orders will appear here.");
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

    /** One order: header, details, timeline and actions. */
    private VBox orderCard(K2703055Order order) {
        Label id = new Label(order.getOrderId());
        id.getStyleClass().add("section-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label total = new Label(K2703055Money.format(orders.getFinalPayable(order.getOrderId())));
        total.getStyleClass().addAll("price", "order-total");
        total.setMinWidth(Region.USE_PREF_SIZE);
        HBox header = new HBox(10, id, K2703055OrderStatusTags.create(order.getStatus()), spacer, total);
        header.setAlignment(Pos.CENTER_LEFT);

        int units = 0;
        for (K2703055OrderItem item : order.getItems()) {
            units += item.getQuantity();
        }
        Label details = new Label("Placed " + order.getPlacedAt().format(K2703055InvoiceGenerator.DATE_FORMAT)
                + "  ·  Delivery " + order.getDeliveryDate().format(K2703055InvoiceGenerator.DELIVERY_DATE_FORMAT)
                + ", " + order.getTimeSlot().getLabel() + "  ·  " + units + (units == 1 ? " item" : " items"));
        details.getStyleClass().add("muted-text");
        details.setWrapText(true);

        Button invoice = new Button("View invoice");
        invoice.getStyleClass().add("secondary-button");
        invoice.setOnAction(event -> new K2703055InvoiceView(orders.getInvoice(order.getOrderId()),
                context.getInvoiceGenerator(), root.getScene().getWindow()).show());
        Button cancel = new Button("Cancel order");
        cancel.getStyleClass().add("secondary-button");
        cancel.setDisable(!order.getState().canCancel());   // the State decides
        cancel.setOnAction(event -> cancel(order));
        HBox actions = new HBox(10, invoice, cancel);
        actions.setAlignment(Pos.CENTER_LEFT);
        if (!order.getState().canCancel() && order.getStatus() != K2703055OrderStatus.CANCELLED) {
            Label why = new Label("Orders can only be cancelled before they are out for delivery.");
            why.getStyleClass().add("hint-text");
            actions.getChildren().add(why);
        }

        VBox card = new VBox(header, details, timeline(order), actions);
        card.getStyleClass().addAll("card", "order-card");
        return card;
    }

    /** Status timeline: the reached steps are filled, the current one is dark. */
    private static HBox timeline(K2703055Order order) {
        Map<K2703055OrderStatus, LocalDateTime> times = order.getStatusTimes();
        boolean cancelled = order.getStatus() == K2703055OrderStatus.CANCELLED;

        List<K2703055OrderStatus> steps = new ArrayList<>();
        for (K2703055OrderStatus status : PATH) {
            if (!cancelled || times.containsKey(status)) {
                steps.add(status);
            }
        }
        if (cancelled) {
            steps.add(K2703055OrderStatus.CANCELLED);
        }

        HBox line = new HBox();
        line.getStyleClass().add("timeline");
        for (int i = 0; i < steps.size(); i++) {
            K2703055OrderStatus status = steps.get(i);
            boolean reached = times.containsKey(status);
            if (i > 0) {
                Region connector = new Region();
                connector.getStyleClass().add("timeline-line");
                if (reached) {
                    connector.getStyleClass().add("done");
                }
                HBox.setHgrow(connector, Priority.ALWAYS);
                VBox holder = new VBox(connector);        // keeps the line level with the dots
                holder.getStyleClass().add("timeline-line-holder");
                HBox.setHgrow(holder, Priority.ALWAYS);
                line.getChildren().add(holder);
            }
            line.getChildren().add(step(status, times.get(status), status == order.getStatus()));
        }
        return line;
    }

    private static VBox step(K2703055OrderStatus status, LocalDateTime time, boolean current) {
        Region dot = new Region();
        dot.getStyleClass().add("timeline-dot");
        Label name = new Label(status.getDisplayName());
        name.getStyleClass().add("timeline-label");
        if (time != null) {
            dot.getStyleClass().add(dotStyle(status, current));
            name.getStyleClass().add("reached");
        }
        Label when = new Label(time == null ? "" : time.format(TIME));
        when.getStyleClass().add("timeline-time");
        VBox step = new VBox(4, dot, name, when);
        step.getStyleClass().add("timeline-step");
        return step;
    }

    /** "cancelled" (grey), "current" (dark green) or "done" (fresh green). */
    private static String dotStyle(K2703055OrderStatus status, boolean current) {
        if (status == K2703055OrderStatus.CANCELLED) {
            return "cancelled";
        }
        return current ? "current" : "done";
    }

    private void cancel(K2703055Order order) {
        boolean confirmed = K2703055Dialogs.confirm(root, "Cancel order " + order.getOrderId() + "?",
                "The order will be cancelled and its items returned to stock. This cannot be undone.",
                "Cancel order", "Keep order");
        if (!confirmed) {
            return;
        }
        try {
            orders.cancelOrder(context.getCurrentCustomer().getNic(), order.getOrderId());
            refresh();
            showNotice("Order " + order.getOrderId() + " was cancelled.", false);
        } catch (K2703055OrderTransitionException | K2703055ValidationException e) {
            refresh();
            showNotice(e.getMessage(), true);
        }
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
