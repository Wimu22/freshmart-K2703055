package lk.freshmart.ui;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * A simple "coming soon" page for screens that are built on a later day
 * (Cart, My orders and the admin Orders screen).
 */
public final class K2703055ComingSoonView {

    private K2703055ComingSoonView() {
        // Only the static factory method is used.
    }

    /**
     * Builds the placeholder page.
     *
     * @param title       the page title, e.g. "Cart"
     * @param description one sentence about what the page will do
     * @return the page node
     */
    public static Node create(String title, String description) {
        Label heading = new Label(title);
        heading.getStyleClass().add("page-title");

        Label badge = new Label("Coming soon");
        badge.getStyleClass().add("tag");
        Label body = new Label(description);
        body.getStyleClass().add("muted-text");
        body.setWrapText(true);

        VBox card = new VBox(badge, body);
        card.getStyleClass().add("card");
        card.setMaxWidth(560);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        VBox page = new VBox(heading, card);
        page.getStyleClass().add("page");
        return page;
    }
}
