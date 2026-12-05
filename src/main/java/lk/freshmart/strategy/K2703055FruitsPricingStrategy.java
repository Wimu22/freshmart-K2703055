package lk.freshmart.strategy;

import java.math.BigDecimal;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Money;

/**
 * STRATEGY pattern – a <b>Concrete Strategy</b>.
 *
 * <p>Pricing rules for <b>Fruits</b> (Table 1): delivery fee LKR 350,
 * minimum order value LKR 2,500, discount 5% and tax 5%.</p>
 */
public class K2703055FruitsPricingStrategy implements K2703055PricingStrategy {

    private static final BigDecimal DELIVERY_FEE = K2703055Money.of("350");
    private static final BigDecimal MINIMUM_ORDER_VALUE = K2703055Money.of("2500");
    private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.05");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.05");

    /** {@inheritDoc} */
    @Override
    public K2703055Category getCategory() {
        return K2703055Category.FRUITS;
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
