package lk.freshmart.state;

/**
 * STATE pattern – a "Concrete State": the order has reached the customer. This
 * is a final state: no further change is allowed.
 */
public class K2703055DeliveredState implements K2703055OrderState {

    @Override
    public K2703055OrderState confirm() {
        throw new K2703055OrderTransitionException("This order has already been delivered.");
    }

    @Override
    public K2703055OrderState dispatch() {
        throw new K2703055OrderTransitionException("This order has already been delivered.");
    }

    @Override
    public K2703055OrderState deliver() {
        throw new K2703055OrderTransitionException("This order has already been delivered.");
    }

    @Override
    public K2703055OrderState cancel() {
        throw new K2703055OrderTransitionException("This order has already been delivered and can no longer be cancelled.");
    }

    @Override
    public String getStatusName() {
        return getStatus().getDisplayName();
    }

    @Override
    public K2703055OrderStatus getStatus() {
        return K2703055OrderStatus.DELIVERED;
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
