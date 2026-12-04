package lk.freshmart.ui;

import javafx.scene.Parent;
import lk.freshmart.model.K2703055Customer;

/**
 * Builds the customer area: the main window with Shop, Cart, My orders and
 * Account in the sidebar, plus Log out.
 */
public final class K2703055CustomerArea {

    private K2703055CustomerArea() {
        // Only the static factory method is used.
    }

    /**
     * Creates the customer area for the logged-in customer.
     *
     * @param context   shared services and session (must have a current customer)
     * @param navigator used for logging out
     * @return the area's root node
     */
    public static Parent create(K2703055AppContext context, K2703055Navigator navigator) {
        K2703055Customer customer = context.getCurrentCustomer();
        K2703055MainWindow window = new K2703055MainWindow("Customer",
                signedInText(customer), navigator::showLogin);

        window.addPage("Shop", () -> new K2703055ShopView(context).getRoot());
        window.addPage("Cart", () -> K2703055ComingSoonView.create("Cart",
                "Review your items, choose a delivery date and time slot, and check out."));
        window.addPage("My orders", () -> K2703055ComingSoonView.create("My orders",
                "Track your orders and cancel them before they go out for delivery."));
        window.addPage("Account", () -> new K2703055AccountView(context,
                updated -> window.setUserLabel(signedInText(updated))).getRoot());
        window.selectPage(0);
        return window.getRoot();
    }

    private static String signedInText(K2703055Customer customer) {
        return "Signed in as\n" + customer.getFullName();
    }
}
