package lk.freshmart.observer;

import java.time.LocalDateTime;

import lk.freshmart.state.K2703055OrderStatus;

/**
 * One message for a customer about a status change of their order, shown in
 * the toast and in the bell's notification list.
 *
 * <p>Everything is fixed when created except the "read" flag.</p>
 */
public class K2703055Notification {

    private final String customerNic;
    private final String orderId;
    private final K2703055OrderStatus status;
    private final String message;
    private final LocalDateTime createdAt;
    private boolean read;

    /**
     * Creates an unread notification.
     *
     * @param customerNic the NIC of the customer it is for
     * @param orderId   the order it is about
     * @param status    the order's new status
     * @param message   the text shown to the customer
     * @param createdAt when the change happened
     */
    public K2703055Notification(String customerNic, String orderId, K2703055OrderStatus status,
                                String message, LocalDateTime createdAt) {
        this.customerNic = customerNic;
        this.orderId = orderId;
        this.status = status;
        this.message = message;
        this.createdAt = createdAt;
    }

    /** @return the NIC of the customer this notification is for */
    public String getCustomerNic() {
        return customerNic;
    }

    /** @return the order ID */
    public String getOrderId() {
        return orderId;
    }

    /** @return the order's new status */
    public K2703055OrderStatus getStatus() {
        return status;
    }

    /** @return the message shown to the customer */
    public String getMessage() {
        return message;
    }

    /** @return when the change happened */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** @return true once the customer has opened the notification list */
    public boolean isRead() {
        return read;
    }

    /** Marks the notification as seen. */
    public void markRead() {
        this.read = true;
    }
}
