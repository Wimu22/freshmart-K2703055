package lk.freshmart.state;

/**
 * STATE pattern – a "Concrete State": the order has been placed and is waiting
 * for an administrator. It can be confirmed or cancelled.
 */
public class K2703055PlacedState implements K2703055OrderState {

    @Override
    public K2703055OrderState confirm() {
        return new K2703055ConfirmedState();
    }

    @Override
    public K2703055OrderState dispatch() {
        throw new K2703055OrderTransitionException("This order must be confirmed before it can be dispatched.");
    }

    @Override
    public K2703055OrderState deliver() {
        throw new K2703055OrderTransitionException("This order must be out for delivery before it can be marked delivered.");
    }

    @Override
    public K2703055OrderState cancel() {
        return new K2703055CancelledState();
    }

    @Override
    public String getStatusName() {
        return getStatus().getDisplayName();
    }

    @Override
    public K2703055OrderStatus getStatus() {
        return K2703055OrderStatus.PLACED;
    }

    @Override
    public boolean canConfirm() {
        return true;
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
        return true;
    }
}
