package lk.freshmart.strategy;

import java.math.BigDecimal;

import lk.freshmart.model.K2703055Category;

/**
 * STRATEGY pattern – the <b>Strategy</b> interface.
 *
 * <p>Describes the pricing rules of one product category (Table 1 of the
 * brief). Each category has its own concrete strategy class. The billing code
 * only ever calls these four methods through this interface, so it never
 * needs to know which category it is dealing with or what the numbers are.</p>
 *
 * <p>Rates are returned as fractions, e.g. 5% is {@code 0.05}.</p>
 */
public interface K2703055PricingStrategy {

    /**
     * Returns the category these rules belong to.
     *
     * @return the category
     */
    K2703055Category getCategory();

    /**
     * Returns the delivery fee for this category.
     *
     * @return the fee in LKR (2 dp)
     */
    BigDecimal getDeliveryFee();

    /**
     * Returns the minimum order value for this category.
     *
     * @return the minimum product total in LKR (2 dp)
     */
    BigDecimal getMinimumOrderValue();

    /**
     * Returns the discount rate, used when the order's product total exceeds
     * LKR 10,000.
     *
     * @return the rate as a fraction, e.g. 0.05 for 5%
     */
    BigDecimal getDiscountRate();

    /**
     * Returns the tax rate.
     *
     * @return the rate as a fraction, e.g. 0.05 for 5%
     */
    BigDecimal getTaxRate();
}
