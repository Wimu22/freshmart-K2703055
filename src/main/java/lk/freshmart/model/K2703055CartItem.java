package lk.freshmart.model;

import java.math.BigDecimal;

/**
 * One line in the shopping cart: a product and how many units the customer
 * wants.
 *
 * <p>Unlike {@link K2703055OrderItem}, a cart item keeps a reference to the
 * live product, so the cart always shows the current price and stock. When
 * the bill is calculated (or, later, the order is placed) each cart item is
 * turned into an order item, which freezes the price.</p>
 */
public class K2703055CartItem {

    private final K2703055Product product;
    private int quantity;

    /**
     * Creates a cart line. Normally only {@link K2703055Cart} does this.
     *
     * @param product  the product
     * @param quantity units wanted (at least 1)
     */
    K2703055CartItem(K2703055Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    /** @return the product in this line */
    public K2703055Product getProduct() {
        return product;
    }

    /** @return the units wanted */
    public int getQuantity() {
        return quantity;
    }

    /** Changes the quantity; the cart checks the limits first. */
    void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /**
     * Returns current unit price × quantity.
     *
     * @return the line total in LKR
     */
    public BigDecimal getLineTotal() {
        return K2703055Money.round(product.getUnitPrice().multiply(BigDecimal.valueOf(quantity)));
    }

    /**
     * Freezes this line into an order item (price snapshot) for billing.
     *
     * @return the matching order item
     */
    public K2703055OrderItem toOrderItem() {
        return new K2703055OrderItem(product, quantity);
    }
}
