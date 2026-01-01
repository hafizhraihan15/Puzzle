package puzzle;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class PuzzleTile extends JPanel {
    private int row, col, targetValue, currentValue;
    private BufferedImage originalImage;
    private BufferedImage tileImage; // Slice image per tile
    private int size;

    public PuzzleTile(int row, int col, BufferedImage image, int size) {
        this.row = row;
        this.col = col;
        this.originalImage = image;
        this.size = size;
        setOpaque(false);
    }

    public void setCurrentValue(int value) {
        this.currentValue = value;
        extractTileImage();
        repaint();
    }

    public void setTargetValue(int value) {
        this.targetValue = value;
    }

    public int getCurrentValue() {
        return currentValue;
    }

    private void extractTileImage() {
        if (originalImage == null || currentValue == 0) {
            tileImage = null;
            return;
        }

        try {
            int imgWidth = originalImage.getWidth();
            int imgHeight = originalImage.getHeight();
            int tileWidth = imgWidth / size;
            int tileHeight = imgHeight / size;
            int targetRow = (currentValue - 1) / size;
            int targetCol = (currentValue - 1) % size;

            tileImage = originalImage.getSubimage(
                    targetCol * tileWidth, targetRow * tileHeight,
                    tileWidth, tileHeight
            );

            System.out.println("✅ Tile(" + row + "," + col + ") = No." + currentValue +
                    " from image[" + targetRow + "," + targetCol + "]");
        } catch (Exception e) {
            System.err.println("Gagal extract tile(" + row + "," + col + ") value=" +
                    currentValue + ": " + e.getMessage());
            tileImage = null;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int w = getWidth() - 2;
        int h = getHeight() - 2;

        if (currentValue == 0) {
            // Empty tile - subtle dark
            g2d.setColor(new Color(60, 60, 80, 140));
            g2d.fillRoundRect(2, 2, w, h, 12, 12);
            g2d.dispose();
            return;
        }
        boolean isNumberMode = (originalImage == null);

        if (isNumberMode) {
            float hue = (currentValue - 1) / (float) (size * size - 1);
            Color baseColor = Color.getHSBColor(hue, 0.3f, 0.95f); // Warna solid cerah
            g2d.setColor(baseColor);
            g2d.fillRoundRect(1, 1, w, h, 12, 12);
        } else if (tileImage != null) {
            g2d.drawImage(tileImage, 1, 1, w, h, null);
        } else {
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.fillRoundRect(1, 1, w, h, 12, 12);
        }
        g2d.setColor(new Color(0, 0, 0, 60));
        g2d.fillRoundRect(3, 3, w - 4, h - 4, 12, 12);
        g2d.setStroke(new BasicStroke(3));
        g2d.setColor(new Color(100, 200, 255, 180));
        g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        String num = String.valueOf(currentValue);
        Font font = new Font("Segoe UI", Font.BOLD, 36);
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(num)) / 2;
        int y = (getHeight() + fm.getAscent()) / 2;
        g2d.setColor(new Color(0, 0, 0, 200));
        g2d.drawString(num, x + 2, y + 2);
        g2d.setColor(Color.WHITE);
        g2d.drawString(num, x, y);
        g2d.dispose();
    }
}
