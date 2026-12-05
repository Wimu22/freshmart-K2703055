package lk.freshmart.decorator;

import java.math.BigDecimal;

import lk.freshmart.model.K2703055Money;

/**
 * One line of the bill breakdown shown on the cart and the invoice, for
 * example "Discount – Dairy (8%)  -LKR 240.00".
 *
 * <p>Amounts that reduce the bill (discounts) are negative. The class is
 * immutable.</p>
 */
public final class K2703055BillLine {

    private final K2703055BillLineType type;
    private final String label;
    private final BigDecimal amount;

    /**
     * Creates a bill line.
     *
     * @param type   which bill layer the line belongs to
     * @param label  the text shown to the user
     * @param amount the signed amount in LKR (rounded to 2 dp)
     */
    public K2703055BillLine(K2703055BillLineType type, String label, BigDecimal amount) {
        this.type = type;
        this.label = label;
        this.amount = K2703055Money.round(amount);
    }

    /** @return which bill layer added this line */
    public K2703055BillLineType getType() {
        return type;
    }

    /** @return the text shown to the user */
    public String getLabel() {
        return label;
    }

    /** @return the signed amount in LKR (negative for discounts) */
    public BigDecimal getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return label + ": " + K2703055Money.format(amount);
    }
}
