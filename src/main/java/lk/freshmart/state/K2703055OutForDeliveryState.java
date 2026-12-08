package lk.freshmart.state;

/**
 * STATE pattern – a "Concrete State": the order is on its way. It can only be
 * marked delivered; cancelling is no longer allowed.
 */
public class K2703055OutForDeliveryState implements K2703055OrderState {

    @Override
    public K2703055OrderState confirm() {
        throw new K2703055OrderTransitionException("This order is already out for delivery.");
    }

    @Override
    public K2703055OrderState dispatch() {
        throw new K2703055OrderTransitionException("This order is already out for delivery.");
    }

    @Override
    public K2703055OrderState deliver() {
        return new K2703055DeliveredState();
    }

    @Override
    public K2703055OrderState cancel() {
        throw new K2703055OrderTransitionException("This order is out for delivery and can no longer be cancelled.");
    }

    @Override
    public String getStatusName() {
        return getStatus().getDisplayName();
    }

    @Override
    public K2703055OrderStatus getStatus() {
        return K2703055OrderStatus.OUT_FOR_DELIVERY;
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
        return true;
    }

    @Override
    public boolean canCancel() {
        return false;
    }
}
