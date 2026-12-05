package lk.freshmart.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Small helper for money values.
 *
 * <p>All money in FreshMart is a {@link BigDecimal} with exactly 2 decimal
 * places, rounded {@link RoundingMode#HALF_UP}. {@code double} is never used
 * for money because it cannot represent values such as 0.10 exactly, which
 * would cause rounding errors on bills. Keeping the rule in one place means
 * every class rounds money the same way.</p>
 */
public final class K2703055Money {

    /** Number of decimal places for all money values (LKR cents). */
    public static final int SCALE = 2;

    /** Rounding mode used for all money values. */
    public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    /** Zero rupees, already at the money scale. */
    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(SCALE, ROUNDING);

    private K2703055Money() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Rounds a value to the money scale (2 dp, HALF_UP).
     *
     * @param amount the value to round; must not be null
     * @return the rounded value
     */
    public static BigDecimal round(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount must not be null.");
        }
        return amount.setScale(SCALE, ROUNDING);
    }

    /**
     * Creates a money value from text such as {@code "450.00"}.
     *
     * @param amount the amount as text
     * @return the amount at the money scale
     */
    public static BigDecimal of(String amount) {
        return round(new BigDecimal(amount));
    }

    /**
     * Formats an amount for display, e.g. {@code LKR 12,500.00}.
     *
     * @param amount the amount to format
     * @return the formatted text
     */
    public static String format(BigDecimal amount) {
        return String.format("LKR %,.2f", round(amount));
    }

    /**
     * Formats a rate stored as a fraction as a percentage, e.g. 0.05 -> "5%".
     *
     * @param rate the rate as a fraction
     * @return the percentage text
     */
    public static String formatPercent(BigDecimal rate) {
        return rate.multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString() + "%";
    }
}
