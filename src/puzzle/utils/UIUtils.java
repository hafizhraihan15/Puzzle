package puzzle.utils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class UIUtils {
    public static void paintGradientBackground(Graphics g, int width, int height) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint gradient = new GradientPaint(0, 0, new Color(30, 30, 60),
                width, height, new Color(60, 20, 100));
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, width, height);

        g2d.setColor(new Color(255, 255, 255, 20));
        for (int i = 0; i < 50; i++) {
            int x = (int)(Math.random() * width);
            int y = (int)(Math.random() * height);
            g2d.fillOval(x, y, 2, 2);
        }
    }

    public static void paintGameBackground(Graphics g, int width, int height) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint gp = new GradientPaint(0, 0, new Color(20, 30, 50),
                width, height, new Color(40, 20, 70));
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, width, height);

        g2d.dispose();
    }


    public static void paintShadowGrid(Graphics g, int size, int panelWidth, int panelHeight) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cellSize = Math.min((panelWidth - 80) / size, (panelHeight - 80) / size);
        int totalSize = cellSize * size;
        int offsetX = (panelWidth - totalSize) / 2;
        int offsetY = (panelHeight - totalSize) / 2;

        // Shadow untuk setiap cell
        g2d.setColor(new Color(0, 0, 0, 120));
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int x = offsetX + j * (cellSize + 6) + 4;
                int y = offsetY + i * (cellSize + 6) + 4;
                g2d.fillRoundRect(x, y, cellSize, cellSize, 20, 20);
            }
        }

        g2d.setColor(new Color(100, 200, 255, 60));
        g2d.setStroke(new BasicStroke(8));
        g2d.drawRoundRect(offsetX - 5, offsetY - 5, totalSize + 10, totalSize + 10, 30, 30);
    }


    public static JButton createModernButton(String text, Color primaryColor) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int width = getWidth();
                int height = getHeight();
                Color lightColor = primaryColor.brighter();
                Color darkColor = primaryColor.darker();

                if (getModel().isPressed()) {
                    GradientPaint gradient = new GradientPaint(0, 0, darkColor, 0, height, primaryColor.darker().darker());
                    g2d.setPaint(gradient);
                } else if (getModel().isRollover()) {
                    GradientPaint gradient = new GradientPaint(0, 0, lightColor, 0, height, primaryColor);
                    g2d.setPaint(gradient);
                } else {
                    GradientPaint gradient = new GradientPaint(0, 0, primaryColor, 0, height, darkColor);
                    g2d.setPaint(gradient);
                }

                g2d.fillRoundRect(0, 0, width, height, 20, 20);

                // Border glow
                g2d.setStroke(new BasicStroke(3));
                g2d.setColor(primaryColor.brighter().brighter());
                g2d.drawRoundRect(2, 2, width - 5, height - 5, 20, 20);

                // Text
                FontMetrics fm = g2d.getFontMetrics(getFont());
                int x = (width - fm.stringWidth(getText())) / 2;
                int y = (height + fm.getAscent()) / 2;
                g2d.setColor(Color.WHITE);
                g2d.drawString(getText(), x, y);

                g2d.dispose();
            }
        };

        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorder(new EmptyBorder(15, 30, 15, 30));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void styleLabel(JLabel label) {
        label.setOpaque(false);
        label.setHorizontalTextPosition(JLabel.CENTER);
    }

    public static void addDropShadow(JComponent component) {
        component.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }
}
