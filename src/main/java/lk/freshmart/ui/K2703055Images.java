package lk.freshmart.ui;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import lk.freshmart.model.K2703055Product;

/**
 * Loads pictures from {@code src/main/resources/images/} and shows them
 * cropped to fill a box ("cover" style).
 *
 * <p>Image fallback order for a product: its own photo (e.g.
 * {@code VEG-001.jpg}), then its category photo (e.g. {@code vegetables.jpg}),
 * then a plain green box with text. This way a missing file never breaks the
 * screen.</p>
 */
public final class K2703055Images {

    private static final String FOLDER = "/images/";

    /**
     * Cache of file name -> loaded image (null if the file does not exist), so
     * each picture is read from disk only once even though product cards are
     * rebuilt often.
     */
    private static final Map<String, Image> CACHE = new HashMap<>();

    private K2703055Images() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Loads an image from the images folder.
     *
     * @param fileName e.g. "login.jpg"
     * @return the image, or null if the file is missing or unreadable
     */
    public static Image load(String fileName) {
        if (CACHE.containsKey(fileName)) {
            return CACHE.get(fileName);
        }
        Image image = null;
        try (InputStream stream = K2703055Images.class.getResourceAsStream(FOLDER + fileName)) {
            if (stream != null) {
                Image loaded = new Image(stream);
                image = loaded.isError() ? null : loaded;
            }
        } catch (Exception e) {
            image = null; // treat an unreadable file like a missing one
        }
        CACHE.put(fileName, image);
        return image;
    }

    /**
     * Finds the best picture for a product: its own photo, else its category photo.
     *
     * @param product the product
     * @return the image, or null if neither file exists
     */
    public static Image forProduct(K2703055Product product) {
        Image own = load(product.getProductId() + ".jpg");
        return own != null ? own : load(product.getCategory().getImageFileName());
    }

    /**
     * Builds a box that shows an image cropped to fill it, or a green
     * placeholder with text when there is no image.
     *
     * @param image        the image, or null
     * @param fallbackText text shown when the image is missing
     * @param width        box width, or 0 to fill the available width
     * @param height       box height, or 0 to fill the available height
     * @return the box
     */
    public static StackPane cover(Image image, String fallbackText, double width, double height) {
        return cover(image, fallbackText, width, height, 0);
    }

    /**
     * Same as {@link #cover(Image, String, double, double)} but with rounded
     * corners, used for the product card pictures.
     *
     * @param image        the image, or null
     * @param fallbackText text shown when the image is missing
     * @param width        box width, or 0 to fill the available width
     * @param height       box height, or 0 to fill the available height
     * @param cornerRadius corner radius in pixels (0 = square corners)
     * @return the box
     */
    public static StackPane cover(Image image, String fallbackText, double width, double height,
                                  double cornerRadius) {
        StackPane box = new StackPane();
        box.getStyleClass().add("image-box");
        if (width > 0) {
            box.setMinWidth(width);
            box.setPrefWidth(width);
            box.setMaxWidth(width);
        }
        if (height > 0) {
            box.setMinHeight(height);
            box.setPrefHeight(height);
            box.setMaxHeight(height);
        }

        // Clip so the content never spills outside the (optionally rounded) box.
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(box.widthProperty());
        clip.heightProperty().bind(box.heightProperty());
        clip.setArcWidth(cornerRadius * 2);
        clip.setArcHeight(cornerRadius * 2);
        box.setClip(clip);

        if (image == null) {
            Label text = new Label(fallbackText);
            text.getStyleClass().add("image-fallback-text");
            text.setWrapText(true);
            box.getStyleClass().add("image-fallback");
            box.getChildren().add(text);
            return box;
        }

        ImageView view = new ImageView(image);
        view.setSmooth(true);
        // Unmanaged: the picture is positioned by hand below, so its size
        // never forces the box to grow (the box decides, the picture follows).
        view.setManaged(false);
        box.setMinSize(0, 0);
        box.getChildren().add(view);

        // "Cover": scale so the picture fills the box, cropping the overflow.
        Runnable fit = () -> {
            double scale = Math.max(box.getWidth() / image.getWidth(), box.getHeight() / image.getHeight());
            double fitWidth = image.getWidth() * scale;
            double fitHeight = image.getHeight() * scale;
            view.setFitWidth(fitWidth);
            view.setFitHeight(fitHeight);
            view.relocate((box.getWidth() - fitWidth) / 2, (box.getHeight() - fitHeight) / 2);
        };
        box.widthProperty().addListener((obs, oldValue, newValue) -> fit.run());
        box.heightProperty().addListener((obs, oldValue, newValue) -> fit.run());
        return box;
    }
}
