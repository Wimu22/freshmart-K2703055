package lk.freshmart.state;

/**
 * Thrown when an order is asked to make a status change its current state
 * does not allow, e.g. cancelling an order that is out for delivery.
 *
 * <p>The message is written for the user and can be shown on screen as is.</p>
 */
public class K2703055OrderTransitionException extends IllegalStateException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message a clear, user-friendly reason
     */
    public K2703055OrderTransitionException(String message) {
        super(message);
    }
}
