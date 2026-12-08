package lk.freshmart.model;

import java.math.BigDecimal;

/**
 * One line of an order: a product and the quantity ordered.
 *
 * <p>The product's ID, name, category and unit price are copied (a
 * "snapshot") when the line is created. This way an invoice always shows the
 * price the customer actually paid, even if an administrator later changes
 * the product's price or name. The class is immutable.</p>
 *
 * <p>The line also keeps a link to the live product. It is only used to put
 * the units back into stock if the order is cancelled (assumption 10); the
 * invoice always uses the snapshot values.</p>
 *
 * <p>Stock checks (In Stock, enough units) are NOT done here; they are order
 * rules and are checked by the order builder.</p>
 */
public final class K2703055OrderItem {

    private final K2703055Product product;
    private final String productId;
    private final String productName;
    private final K2703055Category category;
    private final BigDecimal unitPrice;
    private final int quantity;

    /**
     * Creates an order line from a product.
     *
     * @param product  the product being ordered; must not be null
     * @param quantity units ordered; must be at least 1
     * @throws K2703055ValidationException if the product is null or quantity is below 1
     */
    public K2703055OrderItem(K2703055Product product, int quantity) {
        K2703055Validation.requireNonNull(product, "product", "Product");
        if (quantity < 1) {
            throw new K2703055ValidationException("quantity", "Quantity must be at least 1.");
        }
        this.product = product;
        this.productId = product.getProductId();
        this.productName = product.getName();
        this.category = product.getCategory();
        this.unitPrice = product.getUnitPrice();
        this.quantity = quantity;
    }

    /**
     * Returns the live product (current stock), used to reserve and restore
     * stock. Use the getters below for the prices shown on invoices.
     *
     * @return the product
     */
    public K2703055Product getProduct() {
        return product;
    }

    /**
     * Returns the product ID.
     *
     * @return the product ID
     */
    public String getProductId() {
        return productId;
    }

    /**
     * Returns the product name at the time of ordering.
     *
     * @return the product name
     */
    public String getProductName() {
        return productName;
    }

    /**
     * Returns the product category.
     *
     * @return the category
     */
    public K2703055Category getCategory() {
        return category;
    }

    /**
     * Returns the unit price at the time of ordering.
     *
     * @return the unit price in LKR
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /**
     * Returns the quantity ordered.
     *
     * @return the quantity
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Returns unit price × quantity, rounded to 2 dp.
     *
     * @return the line total in LKR
     */
    public BigDecimal getLineTotal() {
        return K2703055Money.round(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }

    @Override
    public String toString() {
        return productId + " x" + quantity;
    }
}
