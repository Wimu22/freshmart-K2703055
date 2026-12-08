package lk.freshmart.observer;

import lk.freshmart.model.K2703055Order;
import lk.freshmart.state.K2703055OrderStatus;

/**
 * OBSERVER pattern – the "Observer" role (report section 3.2).
 *
 * <p>Anything that wants to react to order status changes implements this
 * interface and is attached to the order (the "Subject"). The order calls
 * {@link #onStatusChanged} automatically on every change, so the code that
 * changes a status never has to know who is listening.</p>
 */
public interface K2703055OrderObserver {

    /**
     * Called by the order after its status changed.
     *
     * @param order     the order that changed
     * @param oldStatus the previous status, or {@code null} when the order was just placed
     * @param newStatus the new status
     */
    void onStatusChanged(K2703055Order order, K2703055OrderStatus oldStatus, K2703055OrderStatus newStatus);
}
