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
                "Signed in as\n" + customer.getFullName(), navigator::showLogin);

        window.addPage("Shop", () -> K2703055ComingSoonView.create("Shop",
                "Browse fresh products by category and search by name or product ID."));
        window.addPage("Cart", () -> K2703055ComingSoonView.create("Cart",
                "Review your items, choose a delivery date and time slot, and check out."));
        window.addPage("My orders", () -> K2703055ComingSoonView.create("My orders",
                "Track your orders and cancel them before they go out for delivery."));
        window.addPage("Account", () -> K2703055ComingSoonView.create("Account",
                "View and update your contact and delivery details."));
        window.selectPage(0);
        return window.getRoot();
    }
}
