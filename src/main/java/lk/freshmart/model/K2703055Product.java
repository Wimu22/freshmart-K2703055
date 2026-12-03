package lk.freshmart.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * A product sold by FreshMart.
 *
 * <p>Holds the attributes required by the brief (ID, name, category, unit
 * price, stock status) plus the stock quantity (assumption). Every setter
 * validates its value, so a product can never be in an invalid state.</p>
 *
 * <p>The product ID is the identity: it cannot change after creation, and two
 * products are equal when their IDs are equal.</p>
 */
public class K2703055Product {

    private final String productId;
    private String name;
    private K2703055Category category;
    private BigDecimal unitPrice;
    private int stockQuantity;
    private K2703055StockStatus stockStatus;

    /**
     * Creates a product. The stock status is derived from the quantity
     * (assumption 9).
     *
     * @param productId     unique ID, e.g. "VEG-001" (stored in upper case)
     * @param name          product name
     * @param category      product category
     * @param unitPrice     price per unit in LKR; must be greater than zero
     * @param stockQuantity units in stock; must not be negative
     * @throws K2703055ValidationException if any value is invalid
     */
    public K2703055Product(String productId, String name, K2703055Category category,
                           BigDecimal unitPrice, int stockQuantity) {
        this.productId = K2703055Validation
                .requireNonBlank(productId, "productId", "Product ID").toUpperCase();
        setName(name);
        setCategory(category);
        setUnitPrice(unitPrice);
        setStockQuantity(stockQuantity);
    }

    /**
     * Returns the unique product ID.
     *
     * @return the product ID
     */
    public String getProductId() {
        return productId;
    }

    /**
     * Returns the product name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Changes the product name.
     *
     * @param name the new name; must not be blank
     */
    public void setName(String name) {
        this.name = K2703055Validation.requireNonBlank(name, "name", "Product name");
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
     * Changes the product category.
     *
     * @param category the new category; must not be null
     */
    public void setCategory(K2703055Category category) {
        this.category = K2703055Validation.requireNonNull(category, "category", "Category");
    }

    /**
     * Returns the unit price in LKR (2 dp).
     *
     * @return the unit price
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /**
     * Changes the unit price; it is rounded to 2 dp.
     *
     * @param unitPrice the new price; must be greater than zero
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        K2703055Validation.requireNonNull(unitPrice, "unitPrice", "Unit price");
        if (unitPrice.signum() <= 0) {
            throw new K2703055ValidationException("unitPrice", "Unit price must be greater than zero.");
        }
        this.unitPrice = K2703055Money.round(unitPrice);
    }

    /**
     * Returns the number of units in stock.
     *
     * @return the stock quantity
     */
    public int getStockQuantity() {
        return stockQuantity;
    }

    /**
     * Sets the stock quantity and re-derives the stock status from it
     * (assumption 9).
     *
     * @param stockQuantity the new quantity; must not be negative
     */
    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new K2703055ValidationException("stockQuantity", "Stock quantity cannot be negative.");
        }
        this.stockQuantity = stockQuantity;
        this.stockStatus = K2703055StockStatus.fromQuantity(stockQuantity);
    }

    /**
     * Returns the current stock status.
     *
     * @return the stock status
     */
    public K2703055StockStatus getStockStatus() {
        return stockStatus;
    }

    /**
     * Lets an administrator set the stock status manually (assumption 9),
     * for example to mark an item Out of Stock while it is being recalled.
     * A product with 0 units cannot be marked In Stock or Low Stock, because
     * customers would then be able to order something that does not exist.
     *
     * @param stockStatus the new status; must not be null
     */
    public void setStockStatus(K2703055StockStatus stockStatus) {
        K2703055Validation.requireNonNull(stockStatus, "stockStatus", "Stock status");
        if (stockQuantity == 0 && stockStatus != K2703055StockStatus.OUT_OF_STOCK) {
            throw new K2703055ValidationException("stockStatus",
                    "A product with 0 units must be Out of Stock.");
        }
        this.stockStatus = stockStatus;
    }

    /**
     * Tells whether the product can be ordered. Only In Stock products can be
     * ordered (business rule and assumption 4: Low Stock is not enough).
     *
     * @return true if the status is In Stock
     */
    public boolean isInStock() {
        return stockStatus == K2703055StockStatus.IN_STOCK;
    }

    /**
     * Removes units from stock when an order is placed (assumption 10).
     *
     * @param quantity units to remove; must be positive and not exceed stock
     */
    public void reduceStock(int quantity) {
        if (quantity <= 0) {
            throw new K2703055ValidationException("quantity", "Quantity must be at least 1.");
        }
        if (quantity > stockQuantity) {
            throw new K2703055ValidationException("quantity",
                    "Only " + stockQuantity + " unit(s) of " + name + " are available.");
        }
        setStockQuantity(stockQuantity - quantity);
    }

    /**
     * Puts units back into stock when an order is cancelled (assumption 10).
     *
     * @param quantity units to add back; must be positive
     */
    public void restoreStock(int quantity) {
        if (quantity <= 0) {
            throw new K2703055ValidationException("quantity", "Quantity must be at least 1.");
        }
        setStockQuantity(stockQuantity + quantity);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof K2703055Product)) {
            return false;
        }
        return productId.equals(((K2703055Product) other).productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId);
    }

    @Override
    public String toString() {
        return productId + " - " + name;
    }
}
