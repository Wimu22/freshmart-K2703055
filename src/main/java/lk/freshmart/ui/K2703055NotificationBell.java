package lk.freshmart.ui;

import java.util.List;

import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Popup;
import lk.freshmart.observer.K2703055CustomerNotificationObserver;
import lk.freshmart.observer.K2703055Notification;
import lk.freshmart.service.K2703055InvoiceGenerator;

/**
 * The bell at the top of the customer's sidebar. Its badge shows the number
 * of unread order notifications; clicking it opens the list (newest first)
 * and marks everything as read.
 *
 * <p>The notifications themselves are collected by
 * {@link K2703055CustomerNotificationObserver} (Observer pattern); this class
 * only displays them.</p>
 */
public class K2703055NotificationBell {

    /** A simple bell outline (24 x 24 icon grid). */
    private static final String BELL_SHAPE = "M12 22c1.1 0 2-.9 2-2h-4c0 1.1.9 2 2 2zm6-6v-5c0-3.07-1.64-5.64-4.5-6.32V4"
            + "c0-.83-.67-1.5-1.5-1.5s-1.5.67-1.5 1.5v.68C7.63 5.36 6 7.92 6 11v5l-2 2v1h16v-1l-2-2z";

    private static final double LIST_WIDTH = 300;
    private static final double LIST_MAX_HEIGHT = 380;

    private final K2703055CustomerNotificationObserver notifications;
    private final String nic;
    private final Button button = new Button();
    private final Label badge = new Label();
    private final StackPane root;

    /**
     * Creates the bell for one customer.
     *
     * @param notifications where the notifications are stored
     * @param nic           the logged-in customer's NIC
     */
    public K2703055NotificationBell(K2703055CustomerNotificationObserver notifications, String nic) {
        this.notifications = notifications;
        this.nic = nic;

        SVGPath icon = new SVGPath();
        icon.setContent(BELL_SHAPE);
        icon.getStyleClass().add("bell-icon");
        button.setGraphic(icon);
        button.getStyleClass().add("bell-button");
        button.setTooltip(new Tooltip("Notifications"));
        button.setOnAction(event -> showList());

        badge.getStyleClass().add("bell-badge");
        badge.setMouseTransparent(true);
        StackPane.setAlignment(badge, Pos.TOP_RIGHT);
        root = new StackPane(button, badge);
        root.getStyleClass().add("bell");
        root.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE); // badge sits on the bell itself
        refresh();
    }

    /** Updates the badge with the current unread count (hidden when 0). */
    public void refresh() {
        int unread = notifications.getUnreadCount(nic);
        badge.setText(unread > 99 ? "99+" : String.valueOf(unread));
        badge.setVisible(unread > 0);
    }

    /**
     * Returns the node to place in the sidebar.
     *
     * @return the bell
     */
    public Node getRoot() {
        return root;
    }

    /** Opens the notification list next to the bell and marks all as read. */
    private void showList() {
        Label title = new Label("Notifications");
        title.getStyleClass().add("section-title");

        VBox list = new VBox();
        list.getStyleClass().add("notification-list");
        list.setPrefWidth(LIST_WIDTH);
        List<K2703055Notification> items = notifications.getNotifications(nic);
        if (items.isEmpty()) {
            Label empty = new Label("No notifications yet. You will be told here when an order changes.");
            empty.getStyleClass().add("muted-text");
            empty.setWrapText(true);
            list.getChildren().add(empty);
        }
        for (K2703055Notification notification : items) {
            list.getChildren().add(item(notification));
        }

        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("page-scroll");

        VBox panel = new VBox(title, scroll);
        panel.getStyleClass().add("notification-panel");
        panel.getStylesheets().add(K2703055FreshMartApp.stylesheetUrl());

        Popup popup = new Popup();
        popup.setAutoHide(true);
        popup.getContent().add(panel);
        // Show the whole list when it is short; scroll when it is long.
        panel.applyCss();
        scroll.setPrefViewportHeight(Math.min(LIST_MAX_HEIGHT, list.prefHeight(LIST_WIDTH)));
        Bounds bounds = button.localToScreen(button.getBoundsInLocal());
        popup.show(button, bounds.getMaxX() + 12, bounds.getMinY());

        notifications.markAllRead(nic);
        refresh();
    }

    private static VBox item(K2703055Notification notification) {
        Label message = new Label(notification.getMessage());
        message.getStyleClass().add("notification-text");
        message.setWrapText(true);
        Label time = new Label(notification.getOrderId() + " · "
                + notification.getCreatedAt().format(K2703055InvoiceGenerator.DATE_FORMAT));
        time.getStyleClass().add("hint-text");
        VBox box = new VBox(2, message, time);
        box.getStyleClass().add("notification-item");
        if (!notification.isRead()) {
            box.getStyleClass().add("unread");
        }
        return box;
    }
}
