package lk.freshmart.service;

import java.math.BigDecimal;
import java.util.List;

import lk.freshmart.decorator.K2703055Bill;
import lk.freshmart.decorator.K2703055BillLine;
import lk.freshmart.decorator.K2703055BillLineType;
import lk.freshmart.decorator.K2703055DeliveryFeeDecorator;
import lk.freshmart.decorator.K2703055DiscountDecorator;
import lk.freshmart.decorator.K2703055ProductTotalBill;
import lk.freshmart.decorator.K2703055TaxDecorator;
import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.model.K2703055OrderItem;
import lk.freshmart.strategy.K2703055PricingStrategyRegistry;

/**
 * Calculates bills (report section 2.6).
 *
 * <p>It builds the bill with the DECORATOR pattern, always in the order the
 * brief requires:</p>
 * <ol>
 *   <li>{@link K2703055ProductTotalBill} – product total</li>
 *   <li>{@link K2703055DiscountDecorator} – category discount if eligible</li>
 *   <li>{@link K2703055DeliveryFeeDecorator} – delivery fee</li>
 *   <li>{@link K2703055TaxDecorator} – tax per category</li>
 *   <li>the outermost layer's amount is the final payable</li>
 * </ol>
 * <p>All category rates come from the STRATEGY registry, so this class has
 * no category names, rates or if/else per category in it.</p>
 */
public class K2703055BillingService {

    private final K2703055PricingStrategyRegistry pricing;

    /**
     * Creates the service.
     *
     * @param pricing the pricing strategies to bill with
     */
    public K2703055BillingService(K2703055PricingStrategyRegistry pricing) {
        this.pricing = pricing;
    }

    /**
     * Calculates the bill for a list of items.
     *
     * @param items the items to bill (an empty list gives an all-zero bill)
     * @return every amount separately, plus the bill lines
     */
    public K2703055BillSummary calculate(List<K2703055OrderItem> items) {
        K2703055Bill bill = new K2703055ProductTotalBill(items);   // step 1
        bill = new K2703055DiscountDecorator(bill, pricing);         // step 2
        bill = new K2703055DeliveryFeeDecorator(bill, pricing);      // step 3
        bill = new K2703055TaxDecorator(bill, pricing);              // step 4

        List<K2703055BillLine> lines = bill.getBreakdown();
        return new K2703055BillSummary(
                sum(lines, K2703055BillLineType.PRODUCT_TOTAL),
                sum(lines, K2703055BillLineType.DISCOUNT).negate(),
                sum(lines, K2703055BillLineType.DELIVERY_FEE),
                sum(lines, K2703055BillLineType.TAX),
                bill.getAmount(),                                    // step 5
                getMinimumOrderValue(items),
                lines);
    }

    /**
     * Returns the minimum order value for a mix of categories: the
     * <b>highest</b> minimum among the categories present (assumption 1).
     *
     * @param items the items in the order
     * @return the minimum product total in LKR (0.00 for no items)
     */
    public BigDecimal getMinimumOrderValue(List<K2703055OrderItem> items) {
        BigDecimal highest = K2703055Money.ZERO;
        for (K2703055OrderItem item : items) {
            K2703055Category category = item.getCategory();
            BigDecimal minimum = pricing.getStrategy(category).getMinimumOrderValue();
            if (minimum.compareTo(highest) > 0) {
                highest = minimum;
            }
        }
        return highest;
    }

    /** Adds up the amounts of every line of one type. */
    private static BigDecimal sum(List<K2703055BillLine> lines, K2703055BillLineType type) {
        BigDecimal total = K2703055Money.ZERO;
        for (K2703055BillLine line : lines) {
            if (line.getType() == type) {
                total = total.add(line.getAmount());
            }
        }
        return total;
    }
}
