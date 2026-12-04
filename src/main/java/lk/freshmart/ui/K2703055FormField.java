package lk.freshmart.ui;

import java.util.Map;
import java.util.StringJoiner;

import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.VBox;

/**
 * One labelled input with its own inline error message underneath.
 *
 * <p>All forms (registration, account, product dialog, stock dialog) are
 * built from these, so every invalid field looks the same: a red border and
 * a short message right below it. Typing in the field clears its error.</p>
 */
public class K2703055FormField {

    private final VBox root = new VBox();
    private final Control input;
    private final Label error = new Label();

    /**
     * Wraps any input control (text field, combo box, ...).
     *
     * @param labelText the label shown above the input
     * @param input     the input control
     */
    public K2703055FormField(String labelText, Control input) {
        this.input = input;
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        label.setLabelFor(input);

        input.setMaxWidth(Double.MAX_VALUE);
        error.getStyleClass().add("error-text");
        error.setWrapText(true);
        clearError();

        root.getStyleClass().add("form-field");
        root.getChildren().addAll(label, input, error);

        if (input instanceof TextInputControl) {
            ((TextInputControl) input).textProperty().addListener((obs, oldValue, newValue) -> clearError());
        }
    }

    /**
     * Creates a field with a text box.
     *
     * @param labelText the label shown above the box
     * @param prompt    grey example text shown while the box is empty
     * @return the new field
     */
    public static K2703055FormField text(String labelText, String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        return new K2703055FormField(labelText, field);
    }

    /**
     * Shows each error next to its field. Errors for fields that are not on
     * the form are returned so the caller can show them elsewhere.
     *
     * @param fields field name -> form field
     * @param errors field name -> message (from a validation exception)
     * @return messages that did not match any field (empty if all matched)
     */
    public static String showErrors(Map<String, K2703055FormField> fields, Map<String, String> errors) {
        StringJoiner unmatched = new StringJoiner("\n");
        for (Map.Entry<String, String> entry : errors.entrySet()) {
            K2703055FormField field = fields.get(entry.getKey());
            if (field != null) {
                field.showError(entry.getValue());
            } else {
                unmatched.add(entry.getValue());
            }
        }
        return unmatched.toString();
    }

    /**
     * Clears the errors of several fields.
     *
     * @param fields the fields to clear
     */
    public static void clearErrors(Map<String, K2703055FormField> fields) {
        fields.values().forEach(K2703055FormField::clearError);
    }

    /**
     * Shows an error message under the input and marks it red.
     *
     * @param message the message to show
     */
    public void showError(String message) {
        error.setText(message);
        error.setVisible(true);
        error.setManaged(true);
        if (!input.getStyleClass().contains("field-invalid")) {
            input.getStyleClass().add("field-invalid");
        }
    }

    /** Hides the error message and the red border. */
    public void clearError() {
        error.setText("");
        error.setVisible(false);
        error.setManaged(false);
        input.getStyleClass().remove("field-invalid");
    }

    /**
     * Returns the text typed in a text input (empty for other controls).
     *
     * @return the text
     */
    public String getText() {
        return input instanceof TextInputControl ? ((TextInputControl) input).getText() : "";
    }

    /**
     * Fills a text input.
     *
     * @param text the text to show
     */
    public void setText(String text) {
        if (input instanceof TextInputControl) {
            ((TextInputControl) input).setText(text);
        }
    }

    /**
     * Returns the wrapped input control.
     *
     * @return the input
     */
    public Control getInput() {
        return input;
    }

    /**
     * Returns the node to add to a layout.
     *
     * @return the field's root node
     */
    public VBox getRoot() {
        return root;
    }
}
