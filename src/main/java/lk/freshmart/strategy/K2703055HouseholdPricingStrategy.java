package lk.freshmart.strategy;

import java.math.BigDecimal;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Money;

/**
 * STRATEGY pattern – a <b>Concrete Strategy</b>.
 *
 * <p>Pricing rules for <b>Household Essentials</b> (Table 1): delivery fee LKR 500,
 * minimum order value LKR 4,000, discount 10% and tax 10%.</p>
 */
public class K2703055HouseholdPricingStrategy implements K2703055PricingStrategy {

    private static final BigDecimal DELIVERY_FEE = K2703055Money.of("500");
    private static final BigDecimal MINIMUM_ORDER_VALUE = K2703055Money.of("4000");
    private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.10");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.10");

    /** {@inheritDoc} */
    @Override
    public K2703055Category getCategory() {
        return K2703055Category.HOUSEHOLD_ESSENTIALS;
    }

    /** {@inheritDoc} */
    @Override
    public BigDecimal getDeliveryFee() {
        return DELIVERY_FEE;
    }

    /** {@inheritDoc} */
    @Override
    public BigDecimal getMinimumOrderValue() {
        return MINIMUM_ORDER_VALUE;
    }

    /** {@inheritDoc} */
    @Override
    public BigDecimal getDiscountRate() {
        return DISCOUNT_RATE;
    }

    /** {@inheritDoc} */
    @Override
    public BigDecimal getTaxRate() {
        return TAX_RATE;
    }
}
