package lk.freshmart.ui;

import javafx.scene.Parent;
import javafx.scene.Scene;

/**
 * Moves between the app's top-level screens (login, registration, customer
 * area, admin area) inside the same window.
 *
 * <p>It swaps the scene's root node instead of opening new windows, so the
 * user always stays in one window and the single stylesheet attached to the
 * scene styles every screen.</p>
 */
public class K2703055Navigator {

    private final Scene scene;
    private final K2703055AppContext context;

    /**
     * Creates the navigator.
     *
     * @param scene   the window's scene whose root will be swapped
     * @param context the shared application context
     */
    public K2703055Navigator(Scene scene, K2703055AppContext context) {
        this.scene = scene;
        this.context = context;
    }

    /** Shows the login screen and clears any logged-in customer. */
    public void showLogin() {
        context.setCurrentCustomer(null);
        show(new K2703055LoginView(context, this).getRoot());
    }

    /** Shows the customer registration form. */
    public void showRegister() {
        show(new K2703055RegisterView(context, this).getRoot());
    }

    /** Shows the customer area (shop, cart, orders, account). */
    public void showCustomerHome() {
        show(K2703055CustomerArea.create(context, this));
    }

    /** Shows the administrator area (products, inventory, orders). */
    public void showAdminHome() {
        show(K2703055AdminArea.create(context, this));
    }

    private void show(Parent root) {
        scene.setRoot(root);
    }
}
