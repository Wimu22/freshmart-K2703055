package lk.freshmart.service;

import java.math.BigDecimal;
import java.util.List;

import lk.freshmart.decorator.K2703055BillLine;
import lk.freshmart.model.K2703055Money;

/**
 * The result of a bill calculation: every amount separately, plus the
 * detailed lines for the cart preview and the invoice. Immutable.
 *
 * <p>Discount is stored as a positive number (the amount taken off);
 * final payable = product total − discount + delivery fee + tax.</p>
 */
public final class K2703055BillSummary {

    private final BigDecimal productTotal;
    private final BigDecimal discount;
    private final BigDecimal deliveryFee;
    private final BigDecimal tax;
    private final BigDecimal finalPayable;
    private final BigDecimal minimumOrderValue;
    private final List<K2703055BillLine> breakdown;

    /**
     * Creates a summary. Normally only {@link K2703055BillingService} does this.
     *
     * @param productTotal      step 1: sum of unit price × quantity
     * @param discount          step 2: total discount (positive)
     * @param deliveryFee       step 3: delivery fee
     * @param tax               step 4: total tax
     * @param finalPayable      step 5: amount to pay
     * @param minimumOrderValue highest minimum order value of the categories (assumption 1)
     * @param breakdown         all bill lines in layer order
     */
    public K2703055BillSummary(BigDecimal productTotal, BigDecimal discount, BigDecimal deliveryFee,
                               BigDecimal tax, BigDecimal finalPayable, BigDecimal minimumOrderValue,
                               List<K2703055BillLine> breakdown) {
        this.productTotal = K2703055Money.round(productTotal);
        this.discount = K2703055Money.round(discount);
        this.deliveryFee = K2703055Money.round(deliveryFee);
        this.tax = K2703055Money.round(tax);
        this.finalPayable = K2703055Money.round(finalPayable);
        this.minimumOrderValue = K2703055Money.round(minimumOrderValue);
        this.breakdown = List.copyOf(breakdown);
    }

    /** @return step 1: product total */
    public BigDecimal getProductTotal() {
        return productTotal;
    }

    /** @return step 2: discount taken off (0.00 if not eligible) */
    public BigDecimal getDiscount() {
        return discount;
    }

    /** @return step 3: delivery fee */
    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    /** @return step 4: tax added */
    public BigDecimal getTax() {
        return tax;
    }

    /** @return step 5: final payable amount */
    public BigDecimal getFinalPayable() {
        return finalPayable;
    }

    /** @return the minimum product total required for this mix of categories */
    public BigDecimal getMinimumOrderValue() {
        return minimumOrderValue;
    }

    /** @return every bill line, in the order the layers were applied */
    public List<K2703055BillLine> getBreakdown() {
        return breakdown;
    }

    /** @return true if a discount was given */
    public boolean isDiscountApplied() {
        return discount.signum() > 0;
    }

    /** @return true if the product total reaches the minimum order value */
    public boolean meetsMinimumOrderValue() {
        return productTotal.compareTo(minimumOrderValue) >= 0;
    }

    /** @return how much more must be added to reach the minimum (0.00 if reached) */
    public BigDecimal getAmountBelowMinimum() {
        BigDecimal shortfall = minimumOrderValue.subtract(productTotal);
        return shortfall.signum() > 0 ? shortfall : K2703055Money.ZERO;
    }
}
