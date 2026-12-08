package lk.freshmart.model;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import lk.freshmart.observer.K2703055OrderObserver;
import lk.freshmart.state.K2703055OrderState;
import lk.freshmart.state.K2703055OrderStatus;

/**
 * A customer's order (report sections 2.4 and 2.5).
 *
 * <p><b>STATE pattern – the "Context" role.</b> The order keeps its current
 * {@link K2703055OrderState} object and delegates every status change to it
 * ({@link #confirm()}, {@link #dispatch()}, {@link #deliver()},
 * {@link #cancel()}). The state decides whether the change is allowed and
 * returns the next state; the order never checks its status with if/else.</p>
 *
 * <p><b>OBSERVER pattern – the "Subject" role.</b> Observers are attached
 * with {@link #attach}. The order notifies all of them automatically when it
 * is placed and on every later status change, so callers never send
 * notifications themselves.</p>
 *
 * <p>Stock (assumption 10): {@link #place()} takes the ordered units out of
 * stock and {@link #cancel()} puts them back.</p>
 *
 * <p>Orders are created by {@code K2703055OrderBuilder}, which checks every
 * order rule first.</p>
 */
public class K2703055Order {

    private final String orderId;
    private final K2703055Customer customer;
    private final List<K2703055OrderItem> items;
    private final LocalDate deliveryDate;
    private final K2703055TimeSlot timeSlot;
    private final Clock clock;

    /** The current state object (State pattern). */
    private K2703055OrderState state;

    /**
     * When each status was reached, for the status timeline.
     * An {@link EnumMap} keeps the statuses in their natural order.
     */
    private final Map<K2703055OrderStatus, LocalDateTime> statusTimes =
            new EnumMap<>(K2703055OrderStatus.class);

    /** Everyone who wants to hear about status changes (Observer pattern). */
    private final List<K2703055OrderObserver> observers = new ArrayList<>();

    /** True once {@link #place()} has taken the units out of stock. */
    private boolean stockReserved;

    /**
     * Creates an order in its initial state. Use {@code K2703055OrderBuilder}
     * instead of calling this directly: the builder validates the order rules.
     *
     * @param orderId      unique order ID, e.g. "ORD-1001"
     * @param customer     the customer placing the order
     * @param items        the ordered items (at least one)
     * @param deliveryDate the chosen delivery date
     * @param timeSlot     the chosen delivery time slot
     * @param initialState the starting state (Placed)
     * @param clock        the clock used to time-stamp status changes
     */
    public K2703055Order(String orderId, K2703055Customer customer, List<K2703055OrderItem> items,
                         LocalDate deliveryDate, K2703055TimeSlot timeSlot,
                         K2703055OrderState initialState, Clock clock) {
        this.orderId = orderId;
        this.customer = customer;
        this.items = List.copyOf(items);
        this.deliveryDate = deliveryDate;
        this.timeSlot = timeSlot;
        this.clock = clock;
        this.state = initialState;
        statusTimes.put(initialState.getStatus(), LocalDateTime.now(clock));
    }

    /**
     * Places the order: takes every ordered unit out of stock (assumption 10)
     * and notifies the observers that the order was placed. Called once, by
     * the order service, right after the builder created the order.
     *
     * @throws IllegalStateException if the order was already placed
     */
    public void place() {
        if (stockReserved) {
            throw new IllegalStateException("Order " + orderId + " has already been placed.");
        }
        for (K2703055OrderItem item : items) {
            item.getProduct().reduceStock(item.getQuantity());
        }
        stockReserved = true;
        notifyObservers(null, state.getStatus());
    }

    /**
     * Adds an observer that will be told about every status change.
     *
     * @param observer the observer to add (ignored if already attached)
     */
    public void attach(K2703055OrderObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Removes an observer; it is no longer told about changes.
     *
     * @param observer the observer to remove
     */
    public void detach(K2703055OrderObserver observer) {
        observers.remove(observer);
    }

    /** Tells every attached observer about a status change. */
    private void notifyObservers(K2703055OrderStatus oldStatus, K2703055OrderStatus newStatus) {
        for (K2703055OrderObserver observer : new ArrayList<>(observers)) {
            observer.onStatusChanged(this, oldStatus, newStatus);
        }
    }

    /**
     * Confirms the order (administrator). Only allowed when Placed.
     *
     * @throws lk.freshmart.state.K2703055OrderTransitionException if not allowed now
     */
    public void confirm() {
        changeState(state.confirm());
    }

    /**
     * Sends the order out for delivery (administrator). Only allowed when Confirmed.
     *
     * @throws lk.freshmart.state.K2703055OrderTransitionException if not allowed now
     */
    public void dispatch() {
        changeState(state.dispatch());
    }

    /**
     * Marks the order as delivered (administrator). Only allowed when Out for Delivery.
     *
     * @throws lk.freshmart.state.K2703055OrderTransitionException if not allowed now
     */
    public void deliver() {
        changeState(state.deliver());
    }

    /**
     * Cancels the order and puts the units back into stock (assumption 10).
     * Only allowed when Placed or Confirmed (assumption 6).
     *
     * @throws lk.freshmart.state.K2703055OrderTransitionException if not allowed now
     */
    public void cancel() {
        K2703055OrderState next = state.cancel(); // throws first if cancelling is not allowed
        restoreStock();
        changeState(next);
    }

    /** Switches to the next state, records when it happened and notifies the observers. */
    private void changeState(K2703055OrderState next) {
        K2703055OrderStatus oldStatus = state.getStatus();
        state = next;
        statusTimes.put(next.getStatus(), LocalDateTime.now(clock));
        notifyObservers(oldStatus, next.getStatus());
    }

    /** Puts every ordered unit back into stock, if it was taken out. */
    private void restoreStock() {
        if (!stockReserved) {
            return;
        }
        for (K2703055OrderItem item : items) {
            item.getProduct().restoreStock(item.getQuantity());
        }
        stockReserved = false;
    }

    /** @return the order ID, e.g. "ORD-1001" */
    public String getOrderId() {
        return orderId;
    }

    /** @return the customer who placed the order */
    public K2703055Customer getCustomer() {
        return customer;
    }

    /** @return the ordered items (read-only) */
    public List<K2703055OrderItem> getItems() {
        return items;
    }

    /** @return the chosen delivery date */
    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    /** @return the chosen delivery time slot */
    public K2703055TimeSlot getTimeSlot() {
        return timeSlot;
    }

    /** @return when the order was placed */
    public LocalDateTime getPlacedAt() {
        return statusTimes.get(K2703055OrderStatus.PLACED);
    }

    /** @return the current state object (it also tells which actions are allowed) */
    public K2703055OrderState getState() {
        return state;
    }

    /** @return the current status */
    public K2703055OrderStatus getStatus() {
        return state.getStatus();
    }

    /** @return each status reached so far and when (in status order, read-only) */
    public Map<K2703055OrderStatus, LocalDateTime> getStatusTimes() {
        return Collections.unmodifiableMap(statusTimes);
    }

    /** @return true while the units are taken out of stock for this order */
    public boolean isStockReserved() {
        return stockReserved;
    }

    @Override
    public String toString() {
        return orderId + " (" + state.getStatusName() + ")";
    }
}
