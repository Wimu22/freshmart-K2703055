package lk.freshmart.model;

/**
 * Thrown when a value breaks a validation rule (for example an invalid NIC or
 * a negative price).
 *
 * <p>It remembers which field was wrong, so the user interface can show the
 * message inline next to that field instead of crashing.</p>
 */
public class K2703055ValidationException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    private final String field;

    /**
     * Creates a validation error for one field.
     *
     * @param field   the name of the invalid field, e.g. {@code "nic"}
     * @param message a clear message that can be shown to the user
     */
    public K2703055ValidationException(String field, String message) {
        super(message);
        this.field = field;
    }

    /**
     * Returns the name of the invalid field.
     *
     * @return the field name
     */
    public String getField() {
        return field;
    }
}
