package lk.freshmart.ui;

import java.math.BigDecimal;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import lk.freshmart.decorator.K2703055BillLine;
import lk.freshmart.decorator.K2703055BillLineType;
import lk.freshmart.decorator.K2703055DiscountDecorator;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.service.K2703055BillSummary;

/**
 * Draws a bill in the brief's order: product total, discount, delivery fee,
 * tax (each with its per-category lines) and the final payable amount.
 *
 * <p>Shared by the Cart and Checkout screens so the bill always looks the
 * same. It only displays a {@link K2703055BillSummary}; all calculation is
 * done by the billing service.</p>
 */
public final class K2703055BillPanel {

    private K2703055BillPanel() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Builds the bill rows, a divider and the final payable row.
     *
     * @param bill the calculated bill
     * @return the rows, ready to add to a card
     */
    public static VBox create(K2703055BillSummary bill) {
        VBox rows = new VBox(8,
                amountRow("Product total", bill.getProductTotal(), false),
                amountRow("Discount", bill.getDiscount().negate(), false),
                detailLines(bill, K2703055BillLineType.DISCOUNT),
                discountHint(bill),
                amountRow("Delivery fee", bill.getDeliveryFee(), false),
                detailLines(bill, K2703055BillLineType.DELIVERY_FEE),
                amountRow("Tax", bill.getTax(), false),
                detailLines(bill, K2703055BillLineType.TAX));
        return new VBox(12, rows, new Separator(), amountRow("Final payable", bill.getFinalPayable(), true));
    }

    /**
     * Builds the "add more to reach the minimum order" notice (assumption 1).
     *
     * @param bill the calculated bill
     * @return the notice
     */
    public static Label minimumNotice(K2703055BillSummary bill) {
        Label notice = new Label("Minimum order for these categories is "
                + K2703055Money.format(bill.getMinimumOrderValue()) + ". Add "
                + K2703055Money.format(bill.getAmountBelowMinimum()) + " more to check out.");
        notice.getStyleClass().add("info-box");
        notice.setWrapText(true);
        notice.setMinHeight(Region.USE_PREF_SIZE);
        return notice;
    }

    private static HBox amountRow(String label, BigDecimal amount, boolean emphasised) {
        Label name = new Label(label);
        Label value = new Label(signedMoney(amount));
        name.getStyleClass().add(emphasised ? "bill-total-label" : "bill-label");
        value.getStyleClass().add(emphasised ? "bill-total-value" : "bill-value");
        // The label takes the free space and wraps; the amount is never cut off.
        name.setWrapText(true);
        name.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(name, Priority.ALWAYS);
        value.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = new HBox(12, name, value);
        row.setAlignment(Pos.BASELINE_LEFT);
        return row;
    }

    /** Small grey lines under a heading, e.g. "Discount – Dairy (8%)". */
    private static VBox detailLines(K2703055BillSummary bill, K2703055BillLineType type) {
        VBox box = new VBox(2);
        for (K2703055BillLine line : bill.getBreakdown()) {
            boolean show = line.getType() == type && line.getAmount().signum() != 0;
            if (show) {
                HBox row = amountRow(line.getLabel(), line.getAmount(), false);
                row.getStyleClass().add("bill-detail");
                box.getChildren().add(row);
            }
        }
        box.setManaged(!box.getChildren().isEmpty());
        box.setVisible(!box.getChildren().isEmpty());
        return box;
    }

    private static Label discountHint(K2703055BillSummary bill) {
        Label hint = new Label();
        hint.getStyleClass().add("hint-text");
        hint.setWrapText(true);
        String threshold = K2703055Money.format(K2703055DiscountDecorator.DISCOUNT_THRESHOLD);
        if (bill.isDiscountApplied()) {
            hint.setText("Category discounts applied (product total above " + threshold + ").");
        } else {
            // The total must be strictly above the threshold, so one cent more is needed.
            BigDecimal toGo = K2703055DiscountDecorator.DISCOUNT_THRESHOLD.add(new BigDecimal("0.01"))
                    .subtract(bill.getProductTotal());
            hint.setText("Spend over " + threshold + " to get category discounts ("
                    + K2703055Money.format(toGo) + " more).");
        }
        return hint;
    }

    private static String signedMoney(BigDecimal amount) {
        return amount.signum() < 0 ? "- " + K2703055Money.format(amount.negate()) : K2703055Money.format(amount);
    }
}
