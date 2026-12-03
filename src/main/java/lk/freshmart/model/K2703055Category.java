package lk.freshmart.model;

/**
 * The product categories from Table 1 of the brief.
 *
 * <p>This enum deliberately holds only the category's identity and display
 * name. The delivery fee, minimum order value, discount and tax rates are NOT
 * stored here: they belong to the pricing strategies (Strategy pattern, added
 * later), so a rate can change without touching this enum or the billing
 * code.</p>
 */
public enum K2703055Category {

    VEGETABLES("Vegetables", "vegetables.jpg"),
    FRUITS("Fruits", "fruits.jpg"),
    DAIRY("Dairy", "dairy.jpg"),
    HOUSEHOLD_ESSENTIALS("Household Essentials", "household.jpg");

    private final String displayName;
    private final String imageFileName;

    K2703055Category(String displayName, String imageFileName) {
        this.displayName = displayName;
        this.imageFileName = imageFileName;
    }

    /**
     * Returns the name shown to users, e.g. "Household Essentials".
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the fallback image used when a product has no photo of its own.
     *
     * @return the image file name inside {@code /images}
     */
    public String getImageFileName() {
        return imageFileName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
