package lk.freshmart.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * The logged-in layout shared by the customer and admin areas: a deep-green
 * sidebar with navigation buttons on the left and the selected page on the
 * right.
 *
 * <p>Each navigation item is registered with {@link #addPage} together with a
 * small function that builds its page. The page is rebuilt every time it is
 * selected, so it always shows up-to-date data.</p>
 */
public class K2703055MainWindow {

    private final BorderPane root = new BorderPane();
    private final StackPane content = new StackPane();
    private final VBox navBox = new VBox();
    private final List<Button> navButtons = new ArrayList<>();
    private final List<Supplier<Node>> pageFactories = new ArrayList<>();
    private final Label userLabel = new Label();
    private final StackPane brandAction = new StackPane();

    /**
     * Creates the layout.
     *
     * @param areaName  shown under the brand, e.g. "Customer" or "Administrator"
     * @param userLabel who is logged in, shown at the bottom of the sidebar
     * @param onLogout  what to do when "Log out" is clicked
     */
    public K2703055MainWindow(String areaName, String userLabel, Runnable onLogout) {
        root.getStyleClass().add("app-root");
        content.getStyleClass().add("content-area");
        root.setLeft(buildSidebar(areaName, userLabel, onLogout));
        root.setCenter(content);
    }

    /**
     * Adds a navigation item and the page it opens.
     *
     * @param label       the button text, e.g. "Shop"
     * @param pageFactory builds the page each time it is opened
     */
    public void addPage(String label, Supplier<Node> pageFactory) {
        Button button = new Button(label);
        button.getStyleClass().add("nav-button");
        button.setMaxWidth(Double.MAX_VALUE);
        int index = navButtons.size();
        button.setOnAction(event -> selectPage(index));
        navButtons.add(button);
        pageFactories.add(pageFactory);
        navBox.getChildren().add(button);
    }

    /**
     * Opens a page by its position in the sidebar.
     *
     * @param index position of the navigation item (0 = first)
     */
    public void selectPage(int index) {
        for (Button button : navButtons) {
            button.getStyleClass().remove("active");
        }
        navButtons.get(index).getStyleClass().add("active");
        content.getChildren().setAll(pageFactories.get(index).get());
    }

    /**
     * Shows a page that is not in the sidebar (e.g. Checkout, opened from the
     * Cart). The sidebar selection stays as it is.
     *
     * @param page the page to show
     */
    public void showContent(Node page) {
        content.getChildren().setAll(page);
    }

    /**
     * Puts a small control next to the brand at the top of the sidebar
     * (the customer's notification bell).
     *
     * @param action the control to show
     */
    public void setSidebarAction(Node action) {
        brandAction.getChildren().setAll(action);
    }

    /**
     * Shows a small count badge on a navigation button (e.g. the cart count).
     * A count of 0 hides the badge.
     *
     * @param index position of the navigation item (0 = first)
     * @param count the number to show
     */
    public void setNavBadge(int index, int count) {
        Button button = navButtons.get(index);
        if (count <= 0) {
            button.setGraphic(null);
            return;
        }
        Label badge = new Label(String.valueOf(count));
        badge.getStyleClass().add("nav-badge");
        button.setGraphic(badge);
        button.setContentDisplay(ContentDisplay.RIGHT);
        button.setGraphicTextGap(8);
    }

    /**
     * Changes the "signed in as" text, e.g. after the customer edits their name.
     *
     * @param text the new text
     */
    public void setUserLabel(String text) {
        userLabel.setText(text);
    }

    /**
     * Returns the root node to place in the scene.
     *
     * @return the window's root node
     */
    public Parent getRoot() {
        return root;
    }

    /** Builds the sidebar: brand, navigation buttons, user name and log out. */
    private VBox buildSidebar(String areaName, String userLabel, Runnable onLogout) {
        Label brand = new Label("FreshMart");
        brand.getStyleClass().add("sidebar-brand");
        Label area = new Label(areaName);
        area.getStyleClass().add("sidebar-tagline");
        Region brandSpacer = new Region();
        HBox.setHgrow(brandSpacer, Priority.ALWAYS);
        HBox brandRow = new HBox(new VBox(brand, area), brandSpacer, brandAction);
        brandRow.setAlignment(Pos.TOP_LEFT);

        navBox.getStyleClass().add("sidebar-nav");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        this.userLabel.setText(userLabel);
        this.userLabel.getStyleClass().add("sidebar-user");
        this.userLabel.setWrapText(true);

        Button logout = new Button("Log out");
        logout.getStyleClass().addAll("nav-button", "logout-button");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(event -> onLogout.run());

        Label footer = new Label("K2703055 · CI6115");
        footer.getStyleClass().add("sidebar-footer");

        VBox sidebar = new VBox(brandRow, navBox, spacer, this.userLabel, logout, footer);
        sidebar.getStyleClass().add("sidebar");
        return sidebar;
    }
}
