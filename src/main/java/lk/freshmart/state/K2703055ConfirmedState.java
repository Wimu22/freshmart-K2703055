package lk.freshmart.state;

/**
 * STATE pattern – a "Concrete State": an administrator has confirmed the order.
 * It can be dispatched, or still be cancelled.
 */
public class K2703055ConfirmedState implements K2703055OrderState {

    @Override
    public K2703055OrderState confirm() {
        throw new K2703055OrderTransitionException("This order is already confirmed.");
    }

    @Override
    public K2703055OrderState dispatch() {
        return new K2703055OutForDeliveryState();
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
        return K2703055OrderStatus.CONFIRMED;
    }

    @Override
    public boolean canConfirm() {
        return false;
    }

    @Override
    public boolean canDispatch() {
        return true;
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
