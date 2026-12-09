package lk.freshmart.model;

import java.math.BigDecimal;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Shared validation rules and user-friendly error messages.
 *
 * <p>Every rule is written once here and reused by the model classes, the
 * services and the screens, so the same input always gets the same message.</p>
 * <ul>
 *   <li>{@code isValid...} methods return true/false (handy while typing).</li>
 *   <li>{@code ...Error} methods return the error message, or {@code null}
 *       when the value is fine. Services use them to collect every error of a
 *       form at once.</li>
 *   <li>{@code require...} and {@code parse...} methods throw a
 *       {@link K2703055ValidationException} straight away.</li>
 * </ul>
 */
public final class K2703055Validation {

    /** Sri Lankan NIC: old format 9 digits + V/X, or new format 12 digits. */
    private static final Pattern NIC = Pattern.compile("^(\\d{9}[VX]|\\d{12})$");

    /** Contact number: exactly 10 digits (e.g. 0771234567). */
    private static final Pattern PHONE = Pattern.compile("^\\d{10}$");

    /** Simple email check: name@domain.tld (good enough for this system). */
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    /**
     * Product ID: 3–20 letters, digits or hyphens (e.g. VEG-001). Kept simple
     * because the ID is also used as the product's image file name.
     */
    private static final Pattern PRODUCT_ID = Pattern.compile("^[A-Z0-9-]{3,20}$");

    private K2703055Validation() {
        // Utility class: not meant to be instantiated.
    }

    // ------------------------------------------------------------------
    // true / false checks
    // ------------------------------------------------------------------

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

    // ------------------------------------------------------------------
    // error messages (null = valid)
    // ------------------------------------------------------------------

    /**
     * Checks that text is present.
     *
     * @param value the text to check
     * @param label the field name used in the message, e.g. "Full name"
     * @return the error message, or null if valid
     */
    public static String requiredError(String value, String label) {
        return value == null || value.isBlank() ? label + " is required." : null;
    }

    /**
     * Checks a NIC.
     *
     * @param nic the NIC to check
     * @return the error message, or null if valid
     */
    public static String nicError(String nic) {
        String required = requiredError(nic, "NIC");
        if (required != null) {
            return required;
        }
        return isValidNic(nic) ? null
                : "NIC must be 9 digits followed by V or X (e.g. 991234567V), or 12 digits.";
    }

    /**
     * Checks a contact number.
     *
     * @param phone the number to check
     * @return the error message, or null if valid
     */
    public static String phoneError(String phone) {
        String required = requiredError(phone, "Contact number");
        if (required != null) {
            return required;
        }
        return isValidPhone(phone) ? null : "Contact number must be exactly 10 digits (e.g. 0771234567).";
    }

    /**
     * Checks an email address.
     *
     * @param email the email to check
     * @return the error message, or null if valid
     */
    public static String emailError(String email) {
        String required = requiredError(email, "Email");
        if (required != null) {
            return required;
        }
        return isValidEmail(email) ? null : "Please enter a valid email address (e.g. name@example.com).";
    }

    /**
     * Checks a product ID's format (not whether it is unique).
     *
     * @param productId the ID to check
     * @return the error message, or null if valid
     */
    public static String productIdError(String productId) {
        String required = requiredError(productId, "Product ID");
        if (required != null) {
            return required;
        }
        return PRODUCT_ID.matcher(productId.trim().toUpperCase()).matches() ? null
                : "Product ID must be 3–20 letters, numbers or hyphens (e.g. VEG-004).";
    }

    /**
     * Checks a unit price.
     *
     * @param unitPrice the price to check
     * @return the error message, or null if valid
     */
    public static String priceError(BigDecimal unitPrice) {
        if (unitPrice == null) {
            return "Unit price is required.";
        }
        return unitPrice.signum() > 0 ? null : "Unit price must be greater than zero.";
    }

    /**
     * Checks a stock quantity.
     *
     * @param quantity the quantity to check
     * @return the error message, or null if valid
     */
    public static String stockQuantityError(int quantity) {
        return quantity >= 0 ? null : "Stock quantity cannot be negative.";
    }

    // ------------------------------------------------------------------
    // throwing checks and parsers
    // ------------------------------------------------------------------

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
        String error = requiredError(value, label);
        if (error != null) {
            throw new K2703055ValidationException(field, error);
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

    /**
     * Adds an error to a field -> message map if a check returned one. Used to
     * collect every problem in a form before reporting them together.
     *
     * @param errors the map being filled
     * @param field  the field name used in the error
     * @param error  the message from an {@code ...Error} method (null = valid)
     */
    public static void addIfError(Map<String, String> errors, String field, String error) {
        if (error != null) {
            errors.put(field, error);
        }
    }

    /**
     * Throws one exception listing every collected error, if there are any.
     *
     * @param errors field -> message map (empty means valid)
     * @throws K2703055ValidationException if the map is not empty
     */
    public static void throwIfAny(Map<String, String> errors) {
        if (!errors.isEmpty()) {
            throw new K2703055ValidationException(errors);
        }
    }

    /**
     * Throws if a check returned an error message.
     *
     * @param field the field name used in the error
     * @param error the message from an {@code ...Error} method (null = valid)
     * @throws K2703055ValidationException if {@code error} is not null
     */
    public static void throwIfError(String field, String error) {
        if (error != null) {
            throw new K2703055ValidationException(field, error);
        }
    }

    /**
     * Turns text typed by the user (e.g. "450" or "450.50") into a price.
     *
     * @param text  the typed text
     * @param field the field name used in the error
     * @return the price rounded to 2 dp
     * @throws K2703055ValidationException if the text is blank, not a number or not above zero
     */
    public static BigDecimal parsePrice(String text, String field) {
        String clean = requireNonBlank(text, field, "Unit price").replace(",", "");
        BigDecimal price;
        try {
            price = new BigDecimal(clean);
        } catch (NumberFormatException e) {
            throw new K2703055ValidationException(field, "Unit price must be a number (e.g. 450.00).");
        }
        throwIfError(field, priceError(price));
        return K2703055Money.round(price);
    }

    /**
     * Turns text typed by the user into a whole, non-negative quantity.
     *
     * @param text  the typed text
     * @param field the field name used in the error
     * @param label the human-readable field name used in the message
     * @return the quantity
     * @throws K2703055ValidationException if the text is blank, not a whole number or negative
     */
    public static int parseQuantity(String text, String field, String label) {
        String clean = requireNonBlank(text, field, label);
        int quantity;
        try {
            quantity = Integer.parseInt(clean);
        } catch (NumberFormatException e) {
            throw new K2703055ValidationException(field, label + " must be a whole number (e.g. 10).");
        }
        if (quantity < 0) {
            throw new K2703055ValidationException(field, label + " cannot be negative.");
        }
        return quantity;
    }
}
