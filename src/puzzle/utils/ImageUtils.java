package puzzle.utils;

import puzzle.MainApp;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class ImageUtils {

    public static BufferedImage loadDefaultImage(int size) {
        try (InputStream is = ImageUtils.class.getResourceAsStream("/images/default.jpg")) {
            if (is != null) {
                BufferedImage img = ImageIO.read(is);
                return resize(img, 600, 600);
            }
        } catch (IOException e) {
            System.err.println("Default image not found, using numbered pattern");
        }
        return createNumberedImage(size);
    }

    public static BufferedImage loadAndResize(File file, int width, int height) {
        try {
            BufferedImage img = ImageIO.read(file);
            return resize(img, width, height);
        } catch (IOException e) {
            return loadDefaultImage(3);
        }
    }

    private static BufferedImage resize(BufferedImage img, int width, int height) {
        BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = resized.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(img, 0, 0, width, height, null);
        g2d.dispose();
        return resized;
    }

    public static BufferedImage createNumberedImage(int size) {
        int dimension = 200 * size;
        BufferedImage img = new BufferedImage(dimension, dimension, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                float hue = (float) (i * size + j) / (size * size);
                Color color = Color.getHSBColor(hue, 0.7f, 0.9f);
                g2d.setColor(color);
                g2d.fillRect(j * 200, i * 200, 200, 200);
            }
        }
        g2d.setColor(Color.WHITE);
        Font font = new Font("Segoe UI", Font.BOLD, 60);
        g2d.setFont(font);

        for (int i = 0; i < size * size - 1; i++) {
            int row = i / size;
            int col = i % size;
            int x = col * 200 + 70;
            int y = row * 200 + 80;
            g2d.setColor(Color.BLACK);
            g2d.drawString(String.valueOf(i + 1), x + 2, y + 2);
            g2d.setColor(Color.WHITE);
            g2d.drawString(String.valueOf(i + 1), x, y);
        }
        g2d.dispose();
        return img;
    }
    public static BufferedImage createRainbowImage() {
        try {
            return ImageIO.read(ImageUtils.class.getResourceAsStream("/puzzle/images/special.jpeg"));
        } catch (Exception e) {
            return createRainbowImageFallback();
        }
    }
    private static BufferedImage createRainbowImageFallback() {
        int size = 700;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                float hue = (i * 3 + j) / 9f;
                GradientPaint gradient = new GradientPaint(
                        j * 233, i * 233, Color.getHSBColor(hue, 0.9f, 1f),
                        (j + 1) * 233, (i + 1) * 233, Color.getHSBColor(hue, 0.7f, 0.9f)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(j * 233, i * 233, 233, 233, 40, 40);

                if (!(i == 2 && j == 2)) { // Kosongkan pojok kanan bawah
                    g2d.setColor(Color.WHITE);
                    g2d.setFont(new Font("Arial", Font.BOLD, 90));
                    String num = String.valueOf(i * 3 + j + 1);
                    FontMetrics fm = g2d.getFontMetrics();
                    int x = j * 233 + (233 - fm.stringWidth(num)) / 2;
                    int y = i * 233 + 150;
                    g2d.drawString(num, x, y);
                }
            }
        }
        g2d.dispose();
        return img;
    }
}
