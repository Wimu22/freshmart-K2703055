package lk.freshmart.ui;

import java.util.function.Consumer;

import javafx.application.Platform;
import javafx.scene.Parent;
import lk.freshmart.model.K2703055Customer;
import lk.freshmart.observer.K2703055CustomerNotificationObserver;
import lk.freshmart.observer.K2703055Notification;

/**
 * Builds the customer area: the main window with Shop, Cart, My orders and
 * Account in the sidebar, the notification bell, and Log out.
 *
 * <p>While the customer is logged in, it listens to the
 * {@link K2703055CustomerNotificationObserver}: every new notification for
 * this customer shows a toast and updates the bell badge. The listener is
 * removed again on log out.</p>
 */
public final class K2703055CustomerArea {

    private static final int SHOP_PAGE = 0;
    private static final int CART_PAGE = 1;
    private static final int ORDERS_PAGE = 2;

    private final K2703055AppContext context;
    private final K2703055Navigator navigator;
    private final K2703055Customer customer;
    private final K2703055MainWindow window;
    private final K2703055NotificationBell bell;
    private final K2703055CustomerNotificationObserver notifications;
    private final Consumer<K2703055Notification> toastListener = this::onNotification;

    private K2703055CustomerArea(K2703055AppContext context, K2703055Navigator navigator) {
        this.context = context;
        this.navigator = navigator;
        this.customer = context.getCurrentCustomer();
        this.notifications = context.getOrderService().getNotifications();
        this.window = new K2703055MainWindow("Customer", signedInText(customer), this::logOut);
        this.bell = new K2703055NotificationBell(notifications, customer.getNic());
        window.setSidebarAction(bell.getRoot());

        window.addPage("Shop", () -> new K2703055ShopView(context, this::updateCartBadge).getRoot());
        window.addPage("Cart", () -> new K2703055CartView(context, this::updateCartBadge,
                () -> window.selectPage(SHOP_PAGE), this::showCheckout).getRoot());
        window.addPage("My orders", () -> new K2703055MyOrdersView(context,
                () -> window.selectPage(SHOP_PAGE)).getRoot());
        window.addPage("Account", () -> new K2703055AccountView(context,
                updated -> window.setUserLabel(signedInText(updated))).getRoot());
        window.selectPage(SHOP_PAGE);

        notifications.addListener(toastListener);
        int unread = notifications.getUnreadCount(customer.getNic());
        if (unread > 0) {
            // Runs once the area is on screen, so the toast has a window to appear in.
            Platform.runLater(() -> K2703055Toast.show(window.getRoot(), "Welcome back",
                    "You have " + unread + " unread order " + (unread == 1 ? "update" : "updates")
                            + ". Open the bell to read them."));
        }
    }

    /**
     * Creates the customer area for the logged-in customer.
     *
     * @param context   shared services and session (must have a current customer)
     * @param navigator used for logging out
     * @return the area's root node
     */
    public static Parent create(K2703055AppContext context, K2703055Navigator navigator) {
        return new K2703055CustomerArea(context, navigator).window.getRoot();
    }

    private void updateCartBadge() {
        window.setNavBadge(CART_PAGE, context.getCart().getTotalQuantity());
    }

    /** Opens Checkout in place of the Cart (Cart stays selected in the sidebar). */
    private void showCheckout() {
        window.showContent(new K2703055CheckoutView(context, this::updateCartBadge,
                () -> window.selectPage(CART_PAGE), () -> window.selectPage(ORDERS_PAGE),
                () -> window.selectPage(SHOP_PAGE)).getRoot());
    }

    /** A new notification arrived: toast + bell badge (only for this customer). */
    private void onNotification(K2703055Notification notification) {
        if (!notification.getCustomerNic().equals(customer.getNic())) {
            return;
        }
        bell.refresh();
        K2703055Toast.show(window.getRoot(), "Order " + notification.getOrderId() + " · "
                + notification.getStatus().getDisplayName(), notification.getMessage());
    }

    private void logOut() {
        notifications.removeListener(toastListener);
        navigator.showLogin();
    }

    private static String signedInText(K2703055Customer customer) {
        return "Signed in as\n" + customer.getFullName();
    }
}
