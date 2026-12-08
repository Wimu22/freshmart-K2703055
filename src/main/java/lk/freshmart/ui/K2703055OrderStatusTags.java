package lk.freshmart.ui;

import javafx.scene.control.Label;
import lk.freshmart.state.K2703055OrderStatus;

/**
 * Creates the coloured order-status tags used on My orders and the admin
 * Orders screen, so a status always looks the same. Colours live in the
 * stylesheet (greens for progress, grey for Cancelled).
 */
public final class K2703055OrderStatusTags {

    private K2703055OrderStatusTags() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Creates a tag for an order status.
     *
     * @param status the status
     * @return a styled label
     */
    public static Label create(K2703055OrderStatus status) {
        Label tag = new Label(status.getDisplayName());
        tag.getStyleClass().addAll("tag", "tag-status-" + status.name().toLowerCase().replace('_', '-'));
        tag.setMinWidth(Label.USE_PREF_SIZE);
        return tag;
    }
}
