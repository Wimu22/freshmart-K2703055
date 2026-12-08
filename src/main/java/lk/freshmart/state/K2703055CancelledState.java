package lk.freshmart.state;

/**
 * STATE pattern – a "Concrete State": the customer cancelled the order. This is
 * a final state: no further change is allowed.
 */
public class K2703055CancelledState implements K2703055OrderState {

    @Override
    public K2703055OrderState confirm() {
        throw new K2703055OrderTransitionException("This order has been cancelled, so it can no longer be confirmed.");
    }

    @Override
    public K2703055OrderState dispatch() {
        throw new K2703055OrderTransitionException("This order has been cancelled, so it can no longer be dispatched.");
    }

    @Override
    public K2703055OrderState deliver() {
        throw new K2703055OrderTransitionException("This order has been cancelled, so it can no longer be delivered.");
    }

    @Override
    public K2703055OrderState cancel() {
        throw new K2703055OrderTransitionException("This order has already been cancelled.");
    }

    @Override
    public String getStatusName() {
        return getStatus().getDisplayName();
    }

    @Override
    public K2703055OrderStatus getStatus() {
        return K2703055OrderStatus.CANCELLED;
    }

    @Override
    public boolean canConfirm() {
        return false;
    }

    @Override
    public boolean canDispatch() {
        return false;
    }

    @Override
    public boolean canDeliver() {
        return false;
    }

    @Override
    public boolean canCancel() {
        return false;
    }
}
