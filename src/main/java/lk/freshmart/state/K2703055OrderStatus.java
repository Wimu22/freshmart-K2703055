package lk.freshmart.state;

/**
 * The names of the order statuses (assumption 6):
 * Placed -> Confirmed -> Out for Delivery -> Delivered, plus Cancelled.
 *
 * <p>This enum is only a label (used for status tags, the timeline and
 * notifications). The <b>behaviour</b> of each status – which changes are
 * allowed – lives in the matching {@link K2703055OrderState} class.</p>
 */
public enum K2703055OrderStatus {

    PLACED("Placed"),
    CONFIRMED("Confirmed"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String displayName;

    K2703055OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the name shown to users, e.g. "Out for Delivery".
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
