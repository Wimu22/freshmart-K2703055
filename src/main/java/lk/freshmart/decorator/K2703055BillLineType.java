package lk.freshmart.decorator;

/**
 * The kind of a line on the bill. Each bill layer adds lines of its own kind,
 * which lets the billing service add up "all discount lines", "all tax
 * lines" and so on.
 */
public enum K2703055BillLineType {
    PRODUCT_TOTAL,
    DISCOUNT,
    DELIVERY_FEE,
    TAX
}
