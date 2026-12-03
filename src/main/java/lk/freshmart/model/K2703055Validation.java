package lk.freshmart.model;

import java.util.regex.Pattern;

/**
 * Shared validation rules for customer and product data.
 *
 * <p>The {@code isValid...} methods return true/false so the UI can check a
 * field as the user types. The {@code require...} methods throw a
 * {@link K2703055ValidationException} and are used by the model classes, so an
 * invalid object can never be created.</p>
 */
public final class K2703055Validation {

    /** Sri Lankan NIC: old format 9 digits + V/X, or new format 12 digits. */
    private static final Pattern NIC = Pattern.compile("^(\\d{9}[VX]|\\d{12})$");

    /** Contact number: exactly 10 digits (e.g. 0771234567). */
    private static final Pattern PHONE = Pattern.compile("^\\d{10}$");

    /** Simple email check: name@domain.tld (good enough for this system). */
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    private K2703055Validation() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Checks a Sri Lankan NIC (case-insensitive V/X).
     *
     * @param nic the NIC to check
     * @return true if the NIC is in the old or new format
     */
    public static boolean isValidNic(String nic) {
        return nic != null && NIC.matcher(nic.trim().toUpperCase()).matches();
    }

    /**
     * Checks a 10-digit contact number.
     *
     * @param phone the number to check
     * @return true if it has exactly 10 digits
     */
    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE.matcher(phone.trim()).matches();
    }

    /**
     * Checks an email address.
     *
     * @param email the email to check
     * @return true if it looks like a valid email address
     */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL.matcher(email.trim()).matches();
    }

    /**
     * Checks that text is present and returns it trimmed.
     *
     * @param value the text to check
     * @param field the field name used in the error
     * @param label the human-readable field name used in the message
     * @return the trimmed text
     * @throws K2703055ValidationException if the text is null or blank
     */
    public static String requireNonBlank(String value, String field, String label) {
        if (value == null || value.isBlank()) {
            throw new K2703055ValidationException(field, label + " is required.");
        }
        return value.trim();
    }

    /**
     * Checks that a required object is present.
     *
     * @param value the object to check
     * @param field the field name used in the error
     * @param label the human-readable field name used in the message
     * @param <T>   the object type
     * @return the same object
     * @throws K2703055ValidationException if the object is null
     */
    public static <T> T requireNonNull(T value, String field, String label) {
        if (value == null) {
            throw new K2703055ValidationException(field, label + " is required.");
        }
        return value;
    }
}
