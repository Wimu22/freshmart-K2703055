package lk.freshmart.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.model.K2703055Order;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.service.K2703055InvoiceGenerator;
import lk.freshmart.service.K2703055OrderService;
import lk.freshmart.state.K2703055OrderState;
import lk.freshmart.state.K2703055OrderStatus;
import lk.freshmart.state.K2703055OrderTransitionException;

/**
 * Administrator "Orders" screen: advance order status (brief: administrators
 * advance order status).
 *
 * <p>A table lists every order, newest first. For the selected order only
 * the buttons its STATE allows are enabled (Confirm when Placed, Dispatch
 * when Confirmed, Mark delivered when Out for Delivery). Each change is
 * reported to the observers automatically; the audit log below the table is
 * the {@code K2703055OrderAuditLogObserver}'s output, newest first.</p>
 */
public class K2703055AdminOrdersView {

    private final K2703055AppContext context;
    private final K2703055OrderService orders;
    private final VBox root = new VBox();
    private final TableView<K2703055Order> table = new TableView<>();
    private final ListView<String> auditLog = new ListView<>();
    private final Label countLabel = new Label();
    private final Label message = new Label();
    private final Button confirm = new Button("Confirm");
    private final Button dispatch = new Button("Dispatch");
    private final Button deliver = new Button("Mark delivered");
    private final Button invoice = new Button("View invoice");

    /**
     * Builds the screen.
     *
     * @param context shared services
     */
    public K2703055AdminOrdersView(K2703055AppContext context) {
        this.context = context;
        this.orders = context.getOrderService();

        Label title = new Label("Orders");
        title.getStyleClass().add("page-title");
        countLabel.getStyleClass().add("muted-text");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        invoice.getStyleClass().add("secondary-button");
        confirm.getStyleClass().add("primary-button");
        dispatch.getStyleClass().add("primary-button");
        deliver.getStyleClass().add("primary-button");
        invoice.setOnAction(event -> openInvoice());
        confirm.setOnAction(event -> advance(order -> orders.confirmOrder(order.getOrderId()), "confirmed"));
        dispatch.setOnAction(event -> advance(order -> orders.dispatchOrder(order.getOrderId()),
                "sent out for delivery"));
        deliver.setOnAction(event -> advance(order -> orders.deliverOrder(order.getOrderId()),
                "marked as delivered"));
        HBox header = new HBox(10, new VBox(title, countLabel), spacer, invoice, confirm, dispatch, deliver);
        header.setAlignment(Pos.CENTER_LEFT);

        message.setWrapText(true);
        message.setMinHeight(Region.USE_PREF_SIZE);
        hideMessage();

        buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        Label logTitle = new Label("Audit log");
        logTitle.getStyleClass().add("section-title");
        Label logHint = new Label("Every status change, written by the audit-log observer.");
        logHint.getStyleClass().add("hint-text");
        auditLog.getStyleClass().add("audit-log");
        auditLog.setPlaceholder(new Label("No status changes yet."));
        auditLog.setPrefHeight(170);
        auditLog.setMinHeight(120);
        VBox logCard = new VBox(6, logTitle, logHint, auditLog);
        logCard.getStyleClass().add("card");

        root.getStyleClass().add("page");
        root.getChildren().addAll(header, message, table, logCard);
        reload();
    }

    /**
     * Returns the page node.
     *
     * @return the screen's root node
     */
    public Node getRoot() {
        return root;
    }

    private void buildTable() {
        table.getStyleClass().add("fm-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No orders have been placed yet."));
        table.getColumns().add(textColumn("Order ID", 95, K2703055Order::getOrderId));
        table.getColumns().add(textColumn("Customer", 150, o -> o.getCustomer().getFullName()));
        table.getColumns().add(textColumn("Placed", 140,
                o -> o.getPlacedAt().format(K2703055InvoiceGenerator.DATE_FORMAT)));
        table.getColumns().add(textColumn("Delivery", 135,
                o -> o.getDeliveryDate().format(K2703055InvoiceGenerator.DELIVERY_DATE_FORMAT)));
        table.getColumns().add(textColumn("Slot", 95, o -> o.getTimeSlot().getDisplayName()));
        TableColumn<K2703055Order, String> total = textColumn("Total", 120,
                o -> K2703055Money.format(orders.getFinalPayable(o.getOrderId())));
        total.getStyleClass().add("align-right");
        table.getColumns().add(total);
        table.getColumns().add(statusColumn());
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldOrder, newOrder) -> updateButtons());
    }

    private static TableColumn<K2703055Order, String> textColumn(String title, double width,
                                                                 Function<K2703055Order, String> value) {
        TableColumn<K2703055Order, String> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return column;
    }

    /** Status column that shows a coloured tag. */
    private static TableColumn<K2703055Order, K2703055OrderStatus> statusColumn() {
        TableColumn<K2703055Order, K2703055OrderStatus> column = new TableColumn<>("Status");
        column.setPrefWidth(150);
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getStatus()));
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(K2703055OrderStatus status, boolean empty) {
                super.updateItem(status, empty);
                setText(null);
                setGraphic(empty || status == null ? null : K2703055OrderStatusTags.create(status));
            }
        });
        return column;
    }

    /** Enables only the actions the selected order's state allows. */
    private void updateButtons() {
        K2703055Order selected = table.getSelectionModel().getSelectedItem();
        K2703055OrderState state = selected == null ? null : selected.getState();
        invoice.setDisable(selected == null);
        confirm.setDisable(state == null || !state.canConfirm());
        dispatch.setDisable(state == null || !state.canDispatch());
        deliver.setDisable(state == null || !state.canDeliver());
    }

    /** Runs a status change on the selected order and reports the result. */
    private void advance(Consumer<K2703055Order> action, String doneText) {
        K2703055Order selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            action.accept(selected);
            showMessage("Order " + selected.getOrderId() + " was " + doneText + ". The customer has been notified.",
                    false);
        } catch (K2703055OrderTransitionException | K2703055ValidationException e) {
            showMessage(e.getMessage(), true);
        }
        table.refresh();
        updateButtons();
        reloadLog();
    }

    private void openInvoice() {
        K2703055Order selected = table.getSelectionModel().getSelectedItem();
        if (selected != null) {
            new K2703055InvoiceView(orders.getInvoice(selected.getOrderId()), context.getInvoiceGenerator(),
                    root.getScene().getWindow()).show();
        }
    }

    private void reload() {
        table.getItems().setAll(orders.getAllOrders());
        int count = table.getItems().size();
        countLabel.setText(count + (count == 1 ? " order" : " orders") + " · select one to change its status");
        updateButtons();
        reloadLog();
    }

    private void reloadLog() {
        List<String> entries = new ArrayList<>(orders.getAuditLog().getEntries());
        Collections.reverse(entries);
        auditLog.getItems().setAll(entries);
    }

    private void showMessage(String text, boolean error) {
        message.setText(text);
        message.getStyleClass().setAll("label", error ? "error-banner" : "success-text");
        message.setVisible(true);
        message.setManaged(true);
    }

    private void hideMessage() {
        message.setVisible(false);
        message.setManaged(false);
    }
}
