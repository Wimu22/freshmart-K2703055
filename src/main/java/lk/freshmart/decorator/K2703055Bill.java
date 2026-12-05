package lk.freshmart.decorator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055OrderItem;

/**
 * DECORATOR pattern – the <b>Component</b> interface.
 *
 * <p>A bill that can say how much is owed so far and which lines make up that
 * amount. The base bill ({@link K2703055ProductTotalBill}) and every layer
 * wrapped around it ({@link K2703055BillDecorator} subclasses) implement this
 * same interface, so a layer can wrap either the base bill or another
 * layer.</p>
 */
public interface K2703055Bill {

    /**
     * Returns the amount owed after this layer.
     *
     * @return the running total in LKR (2 dp)
     */
    BigDecimal getAmount();

    /**
     * Returns every line added so far, in the order the layers were applied.
     *
     * @return the bill lines (a new list each call)
     */
    List<K2703055BillLine> getBreakdown();

    /**
     * Returns the items being billed (passed unchanged through every layer).
     *
     * @return the order items
     */
    List<K2703055OrderItem> getItems();

    /**
     * Returns the product value of each category in the order <b>after any
     * discount applied so far</b>. The tax layer uses this as its tax base
     * (assumption 3: tax on the discounted product value).
     *
     * @return category -> product value in LKR
     */
    Map<K2703055Category, BigDecimal> getProductValueByCategory();
}
