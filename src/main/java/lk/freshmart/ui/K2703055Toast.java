package lk.freshmart.ui;

import java.util.ArrayList;
import java.util.List;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.Window;
import javafx.util.Duration;

/**
 * A small message that slides in at the bottom-right corner of the window
 * and disappears by itself after a few seconds (used for order status
 * notifications). Clicking it closes it at once.
 *
 * <p>Several toasts stack upwards instead of covering each other.</p>
 */
public final class K2703055Toast {

    private static final double MARGIN = 24;
    private static final double GAP = 10;
    private static final Duration VISIBLE_FOR = Duration.seconds(5);

    /** Toasts currently on screen, oldest first (for stacking). */
    private static final List<Popup> OPEN = new ArrayList<>();

    private K2703055Toast() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Shows a toast in the window that contains {@code anchor}. Does nothing
     * if that node is not on screen.
     *
     * @param anchor  any node in the target window
     * @param title   bold first line, e.g. "Order ORD-1001 · Confirmed"
     * @param message the message text
     */
    public static void show(Node anchor, String title, String message) {
        if (anchor == null || anchor.getScene() == null || anchor.getScene().getWindow() == null) {
            return;
        }
        Window window = anchor.getScene().getWindow();

        Label heading = new Label(title);
        heading.getStyleClass().add("toast-title");
        Label text = new Label(message);
        text.getStyleClass().add("toast-text");
        text.setWrapText(true);
        text.setMaxWidth(300);
        VBox box = new VBox(heading, text);
        box.getStyleClass().add("toast");
        box.getStylesheets().add(K2703055FreshMartApp.stylesheetUrl());

        Popup popup = new Popup();
        popup.getContent().add(box);
        box.setOnMouseClicked(event -> close(popup));
        popup.show(window);
        OPEN.add(popup);
        reposition(window);

        box.setOpacity(0);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), box);
        fadeIn.setToValue(1);
        FadeTransition fadeOut = new FadeTransition(Duration.millis(400), box);
        fadeOut.setToValue(0);
        SequentialTransition life = new SequentialTransition(fadeIn, new PauseTransition(VISIBLE_FOR), fadeOut);
        life.setOnFinished(event -> close(popup));
        life.play();
    }

    private static void close(Popup popup) {
        popup.hide();
        Window owner = popup.getOwnerWindow();
        OPEN.remove(popup);
        if (owner != null) {
            reposition(owner);
        }
    }

    /** Places the newest toast at the bottom-right and stacks older ones above it. */
    private static void reposition(Window window) {
        double bottom = window.getY() + window.getHeight() - MARGIN;
        for (int i = OPEN.size() - 1; i >= 0; i--) {
            Popup popup = OPEN.get(i);
            if (popup.getOwnerWindow() != window) {
                continue;
            }
            popup.setX(window.getX() + window.getWidth() - popup.getWidth() - MARGIN);
            popup.setY(bottom - popup.getHeight());
            bottom -= popup.getHeight() + GAP;
        }
    }
}
