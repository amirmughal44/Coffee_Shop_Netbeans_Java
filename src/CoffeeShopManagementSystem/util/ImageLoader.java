package CoffeeShopManagementSystem.util;

import javax.swing.ImageIcon;
import java.awt.Image;
import java.net.URL;

/**
 * Utility class for loading images from the Image folder
 * Automatically detects image paths and formats
 */
public class ImageLoader {

    private static final String IMAGE_BASE_PATH = "/CoffeeShopManagementSystem/Image/";

    /**
     * Load an image from the Image folder
     * 
     * @param imageName Name of the image file (with or without extension)
     * @return ImageIcon or null if not found
     */
    public static ImageIcon loadImage(String imageName) {
        if (imageName == null || imageName.isEmpty()) {
            return null;
        }

        // Remove leading slash if present
        if (imageName.startsWith("/")) {
            imageName = imageName.substring(1);
        }

        // Try different path formats
        String[] pathsToTry = {
                IMAGE_BASE_PATH + imageName,
                imageName.startsWith("Image/") ? "/CoffeeShopManagementSystem/" + imageName
                        : IMAGE_BASE_PATH + imageName,
                imageName
        };

        for (String path : pathsToTry) {
            URL imageURL = ImageLoader.class.getResource(path);
            if (imageURL != null) {
                return new ImageIcon(imageURL);
            }
        }

        return null;
    }

    /**
     * Load and scale an image
     * 
     * @param imageName Name of the image file
     * @param width     Desired width
     * @param height    Desired height
     * @return Scaled ImageIcon or null if not found
     */
    public static ImageIcon loadScaledImage(String imageName, int width, int height) {
        ImageIcon icon = loadImage(imageName);
        if (icon != null) {
            Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        }
        return null;
    }

    /**
     * Load logo image
     */
    public static ImageIcon loadLogo() {
        return loadImage("logo.png");
    }

    /**
     * Load logo and scale it
     */
    public static ImageIcon loadLogo(int width, int height) {
        return loadScaledImage("logo.png", width, height);
    }

    /**
     * Load login background image
     */
    /**
     * Load login background image (logo1.jpg)
     */
    public static ImageIcon loadLoginBackground() {
        // User requested logo1.jpg for Login, Signup, and ForgetPassword
        ImageIcon icon = loadImage("logo1.jpg");
        if (icon == null) {
            // Fallbacks just in case
            icon = loadImage("Login.jpg");
        }
        if (icon == null) {
            icon = loadImage("LoginPage.jpeg");
        }
        return icon;
    }

    /**
     * Load login page image
     */
    public static ImageIcon loadLoginPage() {
        ImageIcon icon = loadImage("LoginPage.jpeg");
        if (icon == null) {
            icon = loadImage("Login.jpg");
        }
        return icon;
    }

    /**
     * Load coffee background image
     */
    public static ImageIcon loadCoffeeBackground() {
        // Try different possible names
        ImageIcon icon = loadImage("coffeeback.jpg");
        if (icon == null) {
            icon = loadImage("CoffeeBack.jpg");
        }
        if (icon == null) {
            icon = loadImage("coffee_back.jpg");
        }
        return icon;
    }

    /**
     * Check if an image exists
     */
    public static boolean imageExists(String imageName) {
        return loadImage(imageName) != null;
    }
}
