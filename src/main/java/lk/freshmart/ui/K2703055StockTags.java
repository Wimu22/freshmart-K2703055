package lk.freshmart.ui;

import javafx.scene.control.Label;
import lk.freshmart.model.K2703055StockStatus;

/**
 * Creates the small coloured tags that show a stock status: green for In
 * Stock, soft amber for Low Stock and grey for Out of Stock.
 *
 * <p>Used by the admin tables, the inventory screen and the shop cards, so a
 * status always looks the same everywhere. Colours live in the stylesheet.</p>
 */
public final class K2703055StockTags {

    private K2703055StockTags() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Creates a tag for a stock status.
     *
     * @param status the status to show
     * @return a styled label
     */
    public static Label create(K2703055StockStatus status) {
        Label tag = new Label(status.getDisplayName());
        tag.getStyleClass().addAll("tag", styleClassFor(status));
        tag.setMinWidth(Label.USE_PREF_SIZE);
        return tag;
    }

    /**
     * Creates a tag with custom text but the colour of a status, e.g. "Low 2".
     *
     * @param status the status whose colour is used
     * @param text   the text to show
     * @return a styled label
     */
    public static Label create(K2703055StockStatus status, String text) {
        Label tag = create(status);
        tag.setText(text);
        return tag;
    }

    /**
     * Returns the CSS class for a status.
     *
     * @param status the status
     * @return "tag-in-stock", "tag-low-stock" or "tag-out-of-stock"
     */
    public static String styleClassFor(K2703055StockStatus status) {
        switch (status) {
            case LOW_STOCK:
                return "tag-low-stock";
            case OUT_OF_STOCK:
                return "tag-out-of-stock";
            default:
                return "tag-in-stock";
        }
    }
}
