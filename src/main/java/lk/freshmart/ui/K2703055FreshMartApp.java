package lk.freshmart.ui;

import java.net.URL;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

/**
 * The JavaFX application class: creates the shared application context
 * (services + seed data), the window and its single stylesheet, then opens
 * the login screen.
 */
public class K2703055FreshMartApp extends Application {

    /** Classpath location of the one and only stylesheet. */
    public static final String STYLESHEET = "/css/freshmart.css";

    private static final double WINDOW_WIDTH = 1200;
    private static final double WINDOW_HEIGHT = 760;

    /**
     * Builds the scene and shows the main window.
     *
     * @param stage the primary stage supplied by JavaFX
     */
    @Override
    public void start(Stage stage) {
        K2703055AppContext context = K2703055AppContext.createWithSeedData();
        Scene scene = new Scene(new Pane(), WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.getStylesheets().add(stylesheetUrl());
        new K2703055Navigator(scene, context).showLogin();
        installErrorSafetyNet(scene);

        stage.setTitle("FreshMart Grocery Delivery");
        stage.setMinWidth(960);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Resolves the stylesheet on the classpath.
     *
     * @return the stylesheet URL as a string
     * @throws IllegalStateException if the stylesheet is missing from the build
     */
    /**
     * Last safety net: every screen already turns invalid input into an inline
     * message, but if an unexpected error ever reaches the JavaFX thread the
     * user sees a friendly message (and the app keeps running) instead of a
     * button that silently stops working.
     */
    private static void installErrorSafetyNet(Scene scene) {
        Thread.currentThread().setUncaughtExceptionHandler((thread, error) -> {
            error.printStackTrace();
            K2703055Dialogs.inform(scene.getRoot(), "Something went wrong",
                    "That action could not be completed, but your data is safe. Please try again."
                            + "\n\nDetails: " + error.getMessage());
        });
    }

    static String stylesheetUrl() {
        URL url = K2703055FreshMartApp.class.getResource(STYLESHEET);
        if (url == null) {
            throw new IllegalStateException("Stylesheet not found: " + STYLESHEET);
        }
        return url.toExternalForm();
    }
}
