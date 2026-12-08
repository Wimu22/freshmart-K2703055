package lk.freshmart.state;

/**
 * STATE pattern – the "State" role (report section 3.4).
 *
 * <p>One class per order status implements this interface. Each class
 * decides for itself which status changes are allowed:</p>
 * <ul>
 *   <li>an allowed change returns the <b>next state</b> object;</li>
 *   <li>a forbidden change throws {@link K2703055OrderTransitionException}
 *       with a clear message.</li>
 * </ul>
 * <p>The order (the "Context") just keeps the current state and asks it what
 * to do, so there is no status string and no if/else over statuses anywhere.
 * The {@code canX()} methods let screens enable only the valid buttons.</p>
 *
 * <p>Allowed (assumption 6): Placed -> Confirmed -> Out for Delivery ->
 * Delivered; Cancelled only from Placed or Confirmed.</p>
 */
public interface K2703055OrderState {

    /**
     * Confirms the order (administrator).
     *
     * @return the next state
     * @throws K2703055OrderTransitionException if not allowed from this state
     */
    K2703055OrderState confirm();

    /**
     * Sends the order out for delivery (administrator).
     *
     * @return the next state
     * @throws K2703055OrderTransitionException if not allowed from this state
     */
    K2703055OrderState dispatch();

    /**
     * Marks the order as delivered (administrator).
     *
     * @return the next state
     * @throws K2703055OrderTransitionException if not allowed from this state
     */
    K2703055OrderState deliver();

    /**
     * Cancels the order (customer).
     *
     * @return the next state
     * @throws K2703055OrderTransitionException if not allowed from this state
     */
    K2703055OrderState cancel();

    /**
     * Returns the status name shown to users, e.g. "Placed".
     *
     * @return the status name
     */
    String getStatusName();

    /**
     * Returns the status this state stands for.
     *
     * @return the status
     */
    K2703055OrderStatus getStatus();

    /** @return true if {@link #confirm()} is allowed */
    boolean canConfirm();

    /** @return true if {@link #dispatch()} is allowed */
    boolean canDispatch();

    /** @return true if {@link #deliver()} is allowed */
    boolean canDeliver();

    /** @return true if {@link #cancel()} is allowed */
    boolean canCancel();
}
