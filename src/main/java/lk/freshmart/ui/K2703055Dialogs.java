package lk.freshmart.ui;

import java.util.Optional;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.Node;
import javafx.stage.Window;

/**
 * Helpers that give every dialog the FreshMart look (stylesheet, primary and
 * secondary buttons) and a standard confirmation box.
 */
public final class K2703055Dialogs {

    private K2703055Dialogs() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Applies the stylesheet and button styles to a dialog.
     *
     * @param dialog the dialog to style
     * @param owner  a node in the window that opens the dialog (keeps it centred on top)
     */
    public static void style(Dialog<?> dialog, Node owner) {
        DialogPane pane = dialog.getDialogPane();
        pane.getStylesheets().add(K2703055FreshMartApp.stylesheetUrl());
        pane.getStyleClass().add("fm-dialog");
        if (owner != null && owner.getScene() != null) {
            Window window = owner.getScene().getWindow();
            dialog.initOwner(window);
        }
        for (ButtonType type : pane.getButtonTypes()) {
            Button button = (Button) pane.lookupButton(type);
            boolean primary = type.getButtonData() == ButtonBar.ButtonData.OK_DONE;
            button.getStyleClass().add(primary ? "primary-button" : "secondary-button");
        }
    }

    /**
     * Resizes an open dialog so newly shown error messages fit and the
     * buttons stay visible.
     *
     * @param dialog the dialog to resize
     */
    public static void fitToContent(Dialog<?> dialog) {
        Window window = dialog.getDialogPane().getScene().getWindow();
        window.sizeToScene();
    }

    /**
     * Asks the user to confirm an action, e.g. removing a product.
     *
     * @param owner         a node in the window that opens the dialog
     * @param title         short question, e.g. "Remove product?"
     * @param message       what will happen
     * @param confirmText   text of the confirm button, e.g. "Remove"
     * @return true if the user confirmed
     */
    public static boolean confirm(Node owner, String title, String message, String confirmText) {
        return confirm(owner, title, message, confirmText, "Cancel");
    }

    /**
     * Asks the user to confirm an action, with custom text on both buttons
     * (e.g. "Cancel order" / "Keep order", where a plain "Cancel" would be confusing).
     *
     * @param owner       a node in the window that opens the dialog
     * @param title       short question
     * @param message     what will happen
     * @param confirmText text of the confirm button
     * @param backOutText text of the button that closes the dialog without acting
     * @return true if the user confirmed
     */
    public static boolean confirm(Node owner, String title, String message, String confirmText,
                                  String backOutText) {
        ButtonType confirmType = new ButtonType(confirmText, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelType = new ButtonType(backOutText, ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.NONE, message, confirmType, cancelType);
        alert.setTitle(title);
        alert.setHeaderText(title);
        style(alert, owner);
        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == confirmType;
    }

    /**
     * Shows a plain message with a single "OK" button, e.g. for an
     * unexpected error that the screens did not handle themselves.
     *
     * @param owner   a node in the window that opens the dialog
     * @param title   short heading
     * @param message the text to show
     */
    public static void inform(Node owner, String title, String message) {
        ButtonType okType = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        Alert alert = new Alert(Alert.AlertType.NONE, message, okType);
        alert.setTitle(title);
        alert.setHeaderText(title);
        style(alert, owner);
        alert.showAndWait();
    }
}
