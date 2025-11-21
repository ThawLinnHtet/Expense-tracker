package com.budgetmate.utils;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class ImageUtils {

    /**
     * Loads a high-resolution image icon with proper scaling
     * 
     * @param resourcePath Path to the image resource
     * @param targetWidth  Target width for the icon
     * @param targetHeight Target height for the icon
     * @return High-quality ImageIcon
     */
    public static ImageIcon loadHighResIcon(String resourcePath, int targetWidth, int targetHeight) {
        try {
            // Load the original image
            ImageIcon originalIcon = new ImageIcon(ImageUtils.class.getResource(resourcePath));
            if (originalIcon.getImageLoadStatus() != MediaTracker.COMPLETE) {
                System.err.println("Failed to load image: " + resourcePath);
                return originalIcon;
            }

            // Get the original image dimensions
            Image originalImage = originalIcon.getImage();
            int originalWidth = originalImage.getWidth(null);
            int originalHeight = originalImage.getHeight(null);

            // If original is smaller than target, scale up with high quality
            if (originalWidth < targetWidth || originalHeight < targetHeight) {
                // Scale up with high quality
                Image scaledImage = originalImage.getScaledInstance(
                        targetWidth, targetHeight, Image.SCALE_SMOOTH);

                // Convert to BufferedImage for better quality
                BufferedImage bufferedImage = new BufferedImage(
                        targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB);

                Graphics2D g2d = bufferedImage.createGraphics();
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.drawImage(scaledImage, 0, 0, null);
                g2d.dispose();

                return new ImageIcon(bufferedImage);
            } else {
                // Original is larger, scale down with high quality
                Image scaledImage = originalImage.getScaledInstance(
                        targetWidth, targetHeight, Image.SCALE_SMOOTH);
                return new ImageIcon(scaledImage);
            }

        } catch (Exception e) {
            System.err.println("Error loading image: " + resourcePath + " - " + e.getMessage());
            // Return a fallback icon
            return createFallbackIcon(targetWidth, targetHeight);
        }
    }

    /**
     * Loads an icon at its original size (no scaling)
     * 
     * @param resourcePath Path to the image resource
     * @return Original size ImageIcon
     */
    public static ImageIcon loadOriginalIcon(String resourcePath) {
        try {
            ImageIcon icon = new ImageIcon(ImageUtils.class.getResource(resourcePath));
            if (icon.getImageLoadStatus() != MediaTracker.COMPLETE) {
                System.err.println("Failed to load image: " + resourcePath);
            }
            return icon;
        } catch (Exception e) {
            System.err.println("Error loading image: " + resourcePath + " - " + e.getMessage());
            return createFallbackIcon(16, 16);
        }
    }

    /**
     * Creates a fallback icon when image loading fails
     */
    private static ImageIcon createFallbackIcon(int width, int height) {
        BufferedImage fallback = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = fallback.createGraphics();
        g2d.setColor(Color.GRAY);
        g2d.fillRect(0, 0, width, height);
        g2d.setColor(Color.WHITE);
        g2d.drawString("?", width / 2 - 3, height / 2 + 3);
        g2d.dispose();
        return new ImageIcon(fallback);
    }

    /**
     * Gets the device pixel ratio for high-DPI displays
     */
    public static double getDevicePixelRatio() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = ge.getDefaultScreenDevice();
        GraphicsConfiguration gc = gd.getDefaultConfiguration();
        AffineTransform transform = gc.getDefaultTransform();
        return transform.getScaleX();
    }

    /**
     * Scales dimensions based on device pixel ratio
     */
    public static Dimension scaleForDPI(Dimension original) {
        double ratio = getDevicePixelRatio();
        return new Dimension(
                (int) (original.width * ratio),
                (int) (original.height * ratio));
    }
}
