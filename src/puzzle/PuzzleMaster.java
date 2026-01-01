package puzzle;

import puzzle.utils.ImageUtils;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class PuzzleMaster extends JFrame {
    private PuzzlePanel puzzlePanel;
    private int size;
    private BufferedImage originalImage;

    // Constructor 1: Size only (default angka)
    public PuzzleMaster(int size) {
        this.size = size;
        this.originalImage = null;
        initGame(null);
    }

    // Constructor 2: Size + Image (gambar)
    public PuzzleMaster(int size, BufferedImage image) {
        this.size = size;
        this.originalImage = image;
        initGame(null);
    }

    // Constructor 3: Size + File (custom)
    public PuzzleMaster(int size, File imageFile) {
        this.size = size;
        initGame(imageFile);
    }

    private void initGame(File imageFile) {
        setTitle("🧩 Puzzle Slider - " + size + "x" + size);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 850);
        setLocationRelativeTo(null);

        // Load image logic
        if (imageFile != null && imageFile.exists()) {
            originalImage = ImageUtils.loadAndResize(imageFile, 700, 700);
        } else if (originalImage == null) {
            originalImage = null; //
        }

        puzzlePanel = new PuzzlePanel(size, originalImage, this);
        add(puzzlePanel);
        setVisible(true);
        puzzlePanel.startGame();
    }

    @Override
    public void dispose() {
        super.dispose();
        new MainApp().setVisible(true);
    }
}