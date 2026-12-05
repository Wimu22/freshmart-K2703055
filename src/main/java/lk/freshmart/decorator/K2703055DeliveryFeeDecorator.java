package lk.freshmart.decorator;

import java.math.BigDecimal;
import java.util.List;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.strategy.K2703055PricingStrategyRegistry;

/**
 * DECORATOR pattern – <b>Concrete Decorator</b> for bill step 3: the
 * delivery fee.
 *
 * <p>Rule (assumption 2): an order is one delivery, so a mixed-category order
 * pays the <b>highest</b> delivery fee among the categories it contains, read
 * from each category's pricing strategy. An empty bill has no delivery fee.</p>
 */
public class K2703055DeliveryFeeDecorator extends K2703055BillDecorator {

    private final BigDecimal deliveryFee;
    private final K2703055Category chargedCategory;

    /**
     * Adds the delivery fee layer.
     *
     * @param wrapped the bill to wrap (normally the discount layer)
     * @param pricing the pricing strategies
     */
    public K2703055DeliveryFeeDecorator(K2703055Bill wrapped, K2703055PricingStrategyRegistry pricing) {
        super(wrapped, pricing);
        BigDecimal highest = K2703055Money.ZERO;
        K2703055Category highestCategory = null;
        for (K2703055Category category : wrapped.getProductValueByCategory().keySet()) {
            BigDecimal fee = pricing.getStrategy(category).getDeliveryFee();
            if (fee.compareTo(highest) > 0) {
                highest = fee;
                highestCategory = category;
            }
        }
        this.deliveryFee = highest;
        this.chargedCategory = highestCategory;
    }

    /** Amount after delivery = wrapped amount + delivery fee. */
    @Override
    public BigDecimal getAmount() {
        return wrapped.getAmount().add(deliveryFee);
    }

    /** Adds one delivery fee line naming the category whose fee was charged. */
    @Override
    public List<K2703055BillLine> getBreakdown() {
        List<K2703055BillLine> lines = wrapped.getBreakdown();
        String label = chargedCategory == null ? "Delivery fee"
                : "Delivery fee (" + chargedCategory.getDisplayName() + " rate, highest in order)";
        lines.add(new K2703055BillLine(K2703055BillLineType.DELIVERY_FEE, label, deliveryFee));
        return lines;
    }
}
