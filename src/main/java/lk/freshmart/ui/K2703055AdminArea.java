package lk.freshmart.ui;

import javafx.scene.Parent;

/**
 * Builds the administrator area: the main window with Products, Inventory
 * and Orders in the sidebar, plus Log out.
 */
public final class K2703055AdminArea {

    private K2703055AdminArea() {
        // Only the static factory method is used.
    }

    /**
     * Creates the administrator area.
     *
     * @param context   shared services
     * @param navigator used for logging out
     * @return the area's root node
     */
    public static Parent create(K2703055AppContext context, K2703055Navigator navigator) {
        K2703055MainWindow window = new K2703055MainWindow("Administrator",
                "Signed in as\nAdministrator", navigator::showLogin);

        window.addPage("Products", () -> K2703055ComingSoonView.create("Products",
                "Add, edit and remove products, and update stock."));
        window.addPage("Inventory", () -> K2703055ComingSoonView.create("Inventory",
                "See stock levels grouped by category."));
        window.addPage("Orders", () -> K2703055ComingSoonView.create("Orders",
                "Move orders through Placed, Confirmed, Out for Delivery and Delivered."));
        window.selectPage(0);
        return window.getRoot();
    }
}
