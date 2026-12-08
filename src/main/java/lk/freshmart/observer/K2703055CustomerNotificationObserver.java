package lk.freshmart.observer;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import lk.freshmart.model.K2703055Order;
import lk.freshmart.state.K2703055OrderStatus;

/**
 * OBSERVER pattern – a "Concrete Observer": tells customers about every
 * status change of their orders (placed, confirmed, out for delivery,
 * delivered, cancelled).
 *
 * <p>Each change becomes a {@link K2703055Notification} stored under the
 * customer's NIC, so a customer also sees changes that happened while they
 * were logged out (bell badge = unread count). The screens can register a
 * listener to show a toast the moment a notification arrives.</p>
 *
 * <p><b>Data structure choice:</b> a {@link HashMap} keyed by NIC (the same
 * key as the customer store) gives each customer's list in O(1).</p>
 */
public class K2703055CustomerNotificationObserver implements K2703055OrderObserver {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final Map<String, List<K2703055Notification>> notificationsByNic = new HashMap<>();
    private final List<Consumer<K2703055Notification>> listeners = new ArrayList<>();
    private final Clock clock;

    /**
     * Creates the observer.
     *
     * @param clock the clock used to time-stamp notifications
     */
    public K2703055CustomerNotificationObserver(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void onStatusChanged(K2703055Order order, K2703055OrderStatus oldStatus,
                                K2703055OrderStatus newStatus) {
        String nic = order.getCustomer().getNic();
        K2703055Notification notification = new K2703055Notification(nic, order.getOrderId(), newStatus,
                messageFor(order, newStatus), LocalDateTime.now(clock));
        notificationsByNic.computeIfAbsent(nic, key -> new ArrayList<>())
                .add(0, notification); // newest first
        for (Consumer<K2703055Notification> listener : new ArrayList<>(listeners)) {
            listener.accept(notification);
        }
    }

    /** Builds the customer-friendly text for a status change. */
    private static String messageFor(K2703055Order order, K2703055OrderStatus status) {
        String id = order.getOrderId();
        switch (status) {
            case PLACED:
                return "Your order " + id + " has been placed for delivery on "
                        + order.getDeliveryDate().format(DATE) + ", " + order.getTimeSlot().getLabel() + ".";
            case CONFIRMED:
                return "Your order " + id + " has been confirmed.";
            case OUT_FOR_DELIVERY:
                return "Your order " + id + " is out for delivery.";
            case DELIVERED:
                return "Your order " + id + " has been delivered. Enjoy!";
            case CANCELLED:
                return "Your order " + id + " has been cancelled.";
            default:
                return "Your order " + id + " is now " + status.getDisplayName() + ".";
        }
    }

    /**
     * Returns a customer's notifications, newest first.
     *
     * @param nic the customer's NIC
     * @return the notifications (a copy)
     */
    public List<K2703055Notification> getNotifications(String nic) {
        return new ArrayList<>(notificationsByNic.getOrDefault(nic, List.of()));
    }

    /**
     * Counts a customer's unread notifications (the bell badge).
     *
     * @param nic the customer's NIC
     * @return the number of unread notifications
     */
    public int getUnreadCount(String nic) {
        int count = 0;
        for (K2703055Notification notification : notificationsByNic.getOrDefault(nic, List.of())) {
            if (!notification.isRead()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Marks all of a customer's notifications as read.
     *
     * @param nic the customer's NIC
     */
    public void markAllRead(String nic) {
        for (K2703055Notification notification : notificationsByNic.getOrDefault(nic, List.of())) {
            notification.markRead();
        }
    }

    /**
     * Registers code to run whenever a new notification arrives (the UI uses
     * this to show a toast and update the bell badge).
     *
     * @param listener receives each new notification
     */
    public void addListener(Consumer<K2703055Notification> listener) {
        listeners.add(listener);
    }

    /**
     * Removes a listener added with {@link #addListener}, e.g. on log out.
     *
     * @param listener the listener to remove
     */
    public void removeListener(Consumer<K2703055Notification> listener) {
        listeners.remove(listener);
    }
}
