package lk.freshmart.decorator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.model.K2703055OrderItem;

/**
 * DECORATOR pattern – the <b>Concrete Component</b> (the innermost layer).
 *
 * <p>Bill step 1: product total = sum of (unit price × quantity) over all
 * items. It also keeps a subtotal per category, which the discount and tax
 * layers need because every category has its own rates.</p>
 */
public class K2703055ProductTotalBill implements K2703055Bill {

    private final List<K2703055OrderItem> items;
    private final Map<K2703055Category, BigDecimal> valueByCategory = new EnumMap<>(K2703055Category.class);
    private final BigDecimal productTotal;

    /**
     * Creates the base bill.
     *
     * @param items the items to bill (may be empty)
     */
    public K2703055ProductTotalBill(List<K2703055OrderItem> items) {
        this.items = List.copyOf(items);
        BigDecimal total = K2703055Money.ZERO;
        for (K2703055OrderItem item : this.items) {
            valueByCategory.merge(item.getCategory(), item.getLineTotal(), BigDecimal::add);
            total = total.add(item.getLineTotal());
        }
        this.productTotal = K2703055Money.round(total);
    }

    /** {@inheritDoc} */
    @Override
    public BigDecimal getAmount() {
        return productTotal;
    }

    /** {@inheritDoc} */
    @Override
    public List<K2703055BillLine> getBreakdown() {
        List<K2703055BillLine> lines = new ArrayList<>();
        lines.add(new K2703055BillLine(K2703055BillLineType.PRODUCT_TOTAL, "Product total", productTotal));
        return lines;
    }

    /** {@inheritDoc} */
    @Override
    public List<K2703055OrderItem> getItems() {
        return items;
    }

    /** {@inheritDoc} */
    @Override
    public Map<K2703055Category, BigDecimal> getProductValueByCategory() {
        return new EnumMap<>(valueByCategory);
    }
}
