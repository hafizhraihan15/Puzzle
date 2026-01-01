package puzzle;

import puzzle.utils.UIUtils;
import puzzle.utils.ImageUtils;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class MainApp extends JFrame {
    public MainApp() {
        initUI();
    }

    private void initUI() {
        setTitle("🧩 Puzzle Slider");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                UIUtils.paintGradientBackground(g, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setOpaque(false);
        add(mainPanel, BorderLayout.CENTER);

        JLabel title = new JLabel("PUZZLE SLIDER", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 48));
        title.setForeground(Color.WHITE);
        UIUtils.styleLabel(title);

        JLabel subtitle = new JLabel("Made by Irwan, Hafizh, Najwa, Ipit", JLabel.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(200, 220, 255));


        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 25, 25)); // 1 baris 3 kolom
        buttonPanel.setOpaque(false);

        JButton easyBtn = UIUtils.createModernButton("Easy 3x3", new Color(76, 175, 80));
        easyBtn.addActionListener(e -> openPuzzle(3, null));
        buttonPanel.add(easyBtn);

        JButton specialBtn = UIUtils.createModernButton("Special", new Color(255, 193, 7));
        specialBtn.addActionListener(e -> openSpecialImage());
        buttonPanel.add(specialBtn);

        JButton customBtn = UIUtils.createModernButton("Custom", new Color(156, 39, 176));
        customBtn.addActionListener(e -> loadCustomImage());
        buttonPanel.add(customBtn);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(30, 30, 30, 30);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3;
        mainPanel.add(title, gbc);
        gbc.gridy = 1;
        mainPanel.add(subtitle, gbc);
        gbc.gridy = 2; gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(buttonPanel, gbc);

        UIUtils.addDropShadow(mainPanel);
    }

    private void openPuzzle(int size, BufferedImage image) {
        new PuzzleMaster(size, image);
        dispose();
    }

    private void openSpecialImage() {
        BufferedImage specialImg = ImageUtils.createRainbowImage();
        openPuzzle(3, specialImg);
    }

    private void loadCustomImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            new PuzzleMaster(3, chooser.getSelectedFile()); // Pakai File constructor
        }
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {}
            new MainApp().setVisible(true);
        });
    }
}
