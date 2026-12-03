package lk.freshmart.model;

/**
 * Stock status of a product: In Stock, Low Stock or Out of Stock.
 *
 * <p>Assumption 9: the status is normally derived from the stock quantity
 * (0 = Out of Stock, below {@link #LOW_STOCK_THRESHOLD} = Low Stock, otherwise
 * In Stock). An administrator can also set it manually.</p>
 */
public enum K2703055StockStatus {

    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock");

    /** Quantities below this value (but above 0) count as Low Stock. */
    public static final int LOW_STOCK_THRESHOLD = 5;

    private final String displayName;

    K2703055StockStatus(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Works out the stock status for a quantity (assumption 9).
     *
     * @param quantity the units in stock; must not be negative
     * @return the matching stock status
     */
    public static K2703055StockStatus fromQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        if (quantity == 0) {
            return OUT_OF_STOCK;
        }
        if (quantity < LOW_STOCK_THRESHOLD) {
            return LOW_STOCK;
        }
        return IN_STOCK;
    }

    /**
     * Returns the name shown to users, e.g. "Low Stock".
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
