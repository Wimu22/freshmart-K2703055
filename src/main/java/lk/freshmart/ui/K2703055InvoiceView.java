package lk.freshmart.ui;

import java.math.BigDecimal;

import javafx.application.Platform;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import lk.freshmart.decorator.K2703055BillLine;
import lk.freshmart.decorator.K2703055BillLineType;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.model.K2703055OrderItem;
import lk.freshmart.service.K2703055BillSummary;
import lk.freshmart.service.K2703055Invoice;
import lk.freshmart.service.K2703055InvoiceGenerator;

/**
 * A receipt-style window that shows an invoice (report section 2.6).
 *
 * <p>Shows every field the brief requires: customer details, a product
 * table (ID, name, category, unit price, quantity, line total), product
 * total, discounts, delivery fee, tax and the final payable amount. "Copy as
 * text" puts the plain-text receipt from the invoice generator on the
 * clipboard.</p>
 */
public class K2703055InvoiceView {

    private final K2703055Invoice invoice;
    private final K2703055InvoiceGenerator generator;
    private final Stage stage = new Stage();
    private final Label copied = new Label();

    /**
     * Creates the invoice window.
     *
     * @param invoice   the invoice to show
     * @param generator used to produce the plain-text copy
     * @param owner     the main window (the invoice opens on top of it)
     */
    public K2703055InvoiceView(K2703055Invoice invoice, K2703055InvoiceGenerator generator, Window owner) {
        this.invoice = invoice;
        this.generator = generator;

        VBox receipt = new VBox(header(), divider(), customerBlock(), divider(), itemTable(),
                divider(), totalsBlock(), footer());
        receipt.getStyleClass().add("receipt");
        receipt.setMaxWidth(700);

        VBox page = new VBox(receipt, buttonRow());
        page.getStyleClass().add("receipt-page");
        page.setAlignment(Pos.TOP_CENTER);

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("page-scroll");

        Scene scene = new Scene(scroll, 780, 780);
        scene.getStylesheets().add(K2703055FreshMartApp.stylesheetUrl());
        stage.setScene(scene);
        stage.setTitle("Invoice " + invoice.getReference());
        if (owner != null) {
            stage.initOwner(owner);
        }
    }

    /** Opens the window, scrolled to the top of the receipt. */
    public void show() {
        stage.show();
        // JavaFX scrolls to the focused button after showing, so reset afterwards.
        ScrollPane scroll = (ScrollPane) stage.getScene().getRoot();
        Platform.runLater(() -> scroll.setVvalue(0));
    }

    private HBox header() {
        Label brand = new Label("FreshMart");
        brand.getStyleClass().add("receipt-brand");
        Label tagline = new Label(invoice.hasDelivery() ? "Grocery Delivery · Invoice"
                : "Grocery Delivery · Invoice preview");
        tagline.getStyleClass().add("muted-text");
        VBox left = new VBox(2, brand, tagline);

        Label reference = new Label(invoice.getReference());
        reference.getStyleClass().add("receipt-reference");
        Label date = new Label(invoice.getIssuedAt().format(K2703055InvoiceGenerator.DATE_FORMAT));
        date.getStyleClass().add("muted-text");
        VBox right = new VBox(2, reference, date);
        right.setAlignment(Pos.TOP_RIGHT);

        return new HBox(left, spacer(), right);
    }

    private VBox customerBlock() {
        Label title = new Label("Billed to");
        title.getStyleClass().add("receipt-section");

        GridPane grid = new GridPane();
        grid.getStyleClass().add("receipt-details");
        addDetail(grid, 0, "Name", invoice.getCustomerName());
        addDetail(grid, 1, "NIC", invoice.getCustomerNic());
        addDetail(grid, 2, "Contact", invoice.getCustomerContact());
        addDetail(grid, 3, "Email", invoice.getCustomerEmail());
        addDetail(grid, 4, "Delivery address", invoice.getCustomerAddress());
        if (invoice.hasDelivery()) {
            String date = invoice.getDeliveryDate().format(K2703055InvoiceGenerator.DELIVERY_DATE_FORMAT);
            addDetail(grid, 5, "Delivery", date + " · " + invoice.getTimeSlot().getLabel());
        }
        return new VBox(8, title, grid);
    }

    private static void addDetail(GridPane grid, int row, String label, String value) {
        Label name = new Label(label);
        name.getStyleClass().add("muted-text");
        Label text = new Label(value);
        text.getStyleClass().add("receipt-value");
        text.setWrapText(true);
        grid.addRow(row, name, text);
    }

    /** The product table: ID, name, category, unit price, quantity, line total. */
    private GridPane itemTable() {
        GridPane table = new GridPane();
        table.getStyleClass().add("receipt-table");
        String[] headings = {"ID", "Product", "Category", "Unit price", "Qty", "Line total"};
        for (int col = 0; col < headings.length; col++) {
            Label heading = new Label(headings[col]);
            heading.getStyleClass().add("receipt-th");
            heading.setMinWidth(Region.USE_PREF_SIZE);
            table.add(heading, col, 0);
        }
        int row = 1;
        for (K2703055OrderItem item : invoice.getItems()) {
            table.add(cell(item.getProductId()), 0, row);
            Label name = new Label(item.getProductName());
            name.getStyleClass().add("receipt-td");
            name.setWrapText(true); // only the product name may wrap
            table.add(name, 1, row);
            table.add(cell(item.getCategory().getDisplayName()), 2, row);
            table.add(cell(K2703055Money.format(item.getUnitPrice())), 3, row);
            table.add(cell(String.valueOf(item.getQuantity())), 4, row);
            table.add(cell(K2703055Money.format(item.getLineTotal())), 5, row);
            row++;
        }
        ColumnConstraints grow = new ColumnConstraints();
        grow.setHgrow(Priority.ALWAYS);
        table.getColumnConstraints().addAll(new ColumnConstraints(), grow, new ColumnConstraints(),
                rightAligned(), rightAligned(), rightAligned());
        return table;
    }

    private static ColumnConstraints rightAligned() {
        ColumnConstraints column = new ColumnConstraints();
        column.setHalignment(HPos.RIGHT);
        return column;
    }

    /** A table cell that is never cut short. */
    private static Label cell(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("receipt-td");
        label.setMinWidth(Region.USE_PREF_SIZE);
        return label;
    }

    /** Product total, discounts, delivery fee, tax (with per-category lines) and final payable. */
    private VBox totalsBlock() {
        K2703055BillSummary bill = invoice.getBill();
        VBox totals = new VBox(6);
        totals.getChildren().add(totalRow("Product total", bill.getProductTotal(), "receipt-row"));
        addSection(totals, "Discounts", bill.getDiscount().negate(), K2703055BillLineType.DISCOUNT, bill);
        addSection(totals, "Delivery fee", bill.getDeliveryFee(), K2703055BillLineType.DELIVERY_FEE, bill);
        addSection(totals, "Tax", bill.getTax(), K2703055BillLineType.TAX, bill);

        HBox payable = totalRow("Final payable", bill.getFinalPayable(), "receipt-payable");
        totals.getChildren().add(payable);
        return totals;
    }

    private static void addSection(VBox totals, String title, BigDecimal amount,
                                   K2703055BillLineType type, K2703055BillSummary bill) {
        totals.getChildren().add(totalRow(title, amount, "receipt-row"));
        for (K2703055BillLine line : bill.getBreakdown()) {
            if (line.getType() == type) {
                totals.getChildren().add(totalRow(line.getLabel(), line.getAmount(), "receipt-subrow"));
            }
        }
    }

    private static HBox totalRow(String label, BigDecimal amount, String styleClass) {
        Label name = new Label(label);
        name.setWrapText(true);
        name.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(name, Priority.ALWAYS);
        Label value = new Label(K2703055InvoiceGenerator.formatSigned(amount));
        value.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = new HBox(12, name, value);
        row.getStyleClass().add(styleClass);
        row.setAlignment(Pos.BASELINE_LEFT);
        return row;
    }

    private static Label footer() {
        Label thanks = new Label("Thank you for shopping with FreshMart. Prices in Sri Lankan Rupees (LKR).");
        thanks.getStyleClass().add("hint-text");
        thanks.setWrapText(true);
        return thanks;
    }

    private HBox buttonRow() {
        Button copy = new Button("Copy as text");
        copy.getStyleClass().add("secondary-button");
        copy.setOnAction(event -> {
            ClipboardContent content = new ClipboardContent();
            content.putString(generator.toText(invoice));
            Clipboard.getSystemClipboard().setContent(content);
            copied.setText("Copied to clipboard.");
        });
        Button close = new Button("Close");
        close.getStyleClass().add("primary-button");
        close.setOnAction(event -> stage.close());
        copied.getStyleClass().add("hint-text");

        HBox row = new HBox(10, copied, spacer(), copy, close);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(700);
        return row;
    }

    private static Node divider() {
        Region line = new Region();
        line.getStyleClass().add("receipt-divider");
        return line;
    }

    private static Region spacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }
}
