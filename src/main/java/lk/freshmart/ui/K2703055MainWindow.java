package lk.freshmart.ui;

import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * The main window layout: a deep-green sidebar with navigation buttons on the
 * left and a content area on the right.
 *
 * <p>For Day 1 each navigation item only shows a placeholder card; the real
 * screens (Shop, Cart, My orders, Account, admin screens) replace these
 * placeholders on later days. All look-and-feel comes from style classes in
 * {@code freshmart.css}; there are no inline styles here.</p>
 */
public class K2703055MainWindow {

    private static final String[] NAV_ITEMS = {"Shop", "Cart", "My orders", "Account"};

    private final BorderPane root = new BorderPane();
    private final StackPane content = new StackPane();
    private final List<Button> navButtons = new ArrayList<>();

    /** Creates the layout and selects the first navigation item. */
    public K2703055MainWindow() {
        root.getStyleClass().add("app-root");
        content.getStyleClass().add("content-area");
        root.setLeft(buildSidebar());
        root.setCenter(content);
        selectNav(navButtons.get(0));
    }

    /**
     * Returns the root node to place in the scene.
     *
     * @return the window's root node
     */
    public Parent getRoot() {
        return root;
    }

    /** Builds the sidebar: brand name, navigation buttons and footer. */
    private VBox buildSidebar() {
        Label brand = new Label("FreshMart");
        brand.getStyleClass().add("sidebar-brand");
        Label tagline = new Label("Groceries to your door");
        tagline.getStyleClass().add("sidebar-tagline");

        VBox sidebar = new VBox(brand, tagline);
        sidebar.getStyleClass().add("sidebar");

        for (String item : NAV_ITEMS) {
            Button button = new Button(item);
            button.getStyleClass().add("nav-button");
            button.setMaxWidth(Double.MAX_VALUE);
            button.setOnAction(event -> selectNav(button));
            navButtons.add(button);
            sidebar.getChildren().add(button);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Label footer = new Label("K2703055 · CI6115");
        footer.getStyleClass().add("sidebar-footer");
        sidebar.getChildren().addAll(spacer, footer);
        return sidebar;
    }

    /** Marks a navigation button as active and shows its placeholder page. */
    private void selectNav(Button selected) {
        for (Button button : navButtons) {
            button.getStyleClass().remove("active");
        }
        selected.getStyleClass().add("active");
        content.getChildren().setAll(buildPlaceholder(selected.getText()));
    }

    /** Builds a simple card telling the user this screen is coming later. */
    private VBox buildPlaceholder(String title) {
        Label heading = new Label(title);
        heading.getStyleClass().add("page-title");
        Label body = new Label("This screen will be built in a later step.");
        body.getStyleClass().add("muted-text");
        Button primary = new Button("Primary action");
        primary.getStyleClass().add("primary-button");

        VBox card = new VBox(heading, body, primary);
        card.getStyleClass().add("card");
        card.setMaxWidth(520);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        VBox page = new VBox(card);
        page.getStyleClass().add("page");
        page.setAlignment(Pos.TOP_LEFT);
        return page;
    }
}
