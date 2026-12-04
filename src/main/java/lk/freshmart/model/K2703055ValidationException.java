package lk.freshmart.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Thrown when one or more values break a validation rule (for example an
 * invalid NIC or a negative price).
 *
 * <p>It remembers <b>which field</b> each message belongs to, so the user
 * interface can show every message inline next to its own field instead of
 * crashing. One exception can carry several field errors, which lets a form
 * report all of its problems at once.</p>
 */
public class K2703055ValidationException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    /** Field name -> user-friendly message, in the order the errors were found. */
    private final Map<String, String> fieldErrors;

    /**
     * Creates a validation error for one field.
     *
     * @param field   the name of the invalid field, e.g. {@code "nic"}
     * @param message a clear message that can be shown to the user
     */
    public K2703055ValidationException(String field, String message) {
        this(Map.of(field, message));
    }

    /**
     * Creates a validation error for several fields at once.
     *
     * @param fieldErrors field name -> message; must contain at least one entry
     */
    public K2703055ValidationException(Map<String, String> fieldErrors) {
        super(String.join("\n", fieldErrors.values()));
        if (fieldErrors.isEmpty()) {
            throw new IllegalArgumentException("At least one field error is required.");
        }
        this.fieldErrors = new LinkedHashMap<>(fieldErrors);
    }

    /**
     * Returns the name of the first invalid field.
     *
     * @return the field name
     */
    public String getField() {
        return fieldErrors.keySet().iterator().next();
    }

    /**
     * Returns every invalid field with its message.
     *
     * @return a read-only map of field name -> message
     */
    public Map<String, String> getFieldErrors() {
        return Collections.unmodifiableMap(fieldErrors);
    }
}
