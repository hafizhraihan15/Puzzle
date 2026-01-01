package puzzle;

import puzzle.utils.UIUtils;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class PuzzlePanel extends JPanel {
    private int size;
    private PuzzleTile[][] tiles;
    private BufferedImage originalImage;
    private int emptyRow, emptyCol;
    private int stepCount = 0;
    private JLabel stepLabel;
    private PuzzleMaster master;
    private List<Integer> solvableShuffle;

    public PuzzlePanel(int size, BufferedImage image, PuzzleMaster master) {
        this.size = size;
        this.originalImage = image;
        this.master = master;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(Color.DARK_GRAY);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setOpaque(false);

        JButton backBtn = UIUtils.createModernButton("← Back to Menu", new Color(156, 39, 176));
        backBtn.addActionListener(e -> {
                master.dispose();
        });
        topPanel.add(backBtn);

        JPanel gameContainer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                UIUtils.paintGameBackground(g, getWidth(), getHeight());
            }
        };
        gameContainer.setPreferredSize(new Dimension(750, 750));
        gameContainer.setOpaque(false);
        gameContainer.setBorder(BorderFactory.createLineBorder(new Color(100, 200, 255, 150), 4, true));

        JPanel tilePanel = new JPanel(new GridLayout(size, size, 8, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
            }
        };
        tilePanel.setOpaque(false);
        tilePanel.setBackground(new Color(20, 20, 40, 200));
        tilePanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        tiles = new PuzzleTile[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                tiles[i][j] = new PuzzleTile(i, j, originalImage, size);
                tilePanel.add(tiles[i][j]);
            }
        }

        gameContainer.add(tilePanel, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        controlPanel.setOpaque(false);

        stepLabel = new JLabel("Steps: 0", JLabel.CENTER);
        stepLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        stepLabel.setForeground(new Color(255, 255, 255, 220));
        stepLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JButton solveBtn = UIUtils.createModernButton("Solve", new Color(156, 39, 176));
        JButton resetBtn = UIUtils.createModernButton("Reset", new Color(76, 175, 80));

        solveBtn.addActionListener(e -> autoSolve());
        resetBtn.addActionListener(e -> resetGame());

        controlPanel.add(stepLabel);
        controlPanel.add(solveBtn);
        controlPanel.add(resetBtn);

        add(topPanel, BorderLayout.NORTH);
        add(gameContainer, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);

        SwingUtilities.invokeLater(() -> {
            generateSolvablePuzzle();
            startGame();
        });
    }

    private void generateSolvablePuzzle() {
        solvableShuffle = generateSolvableState(size);
        applyState(solvableShuffle);
        updateEmptyPosition();
    }

    private List<Integer> generateSolvableState(int n) {
        List<Integer> tiles = new ArrayList<>();
        for (int i = 0; i < n * n - 1; i++) tiles.add(i + 1);
        tiles.add(0);
        do {
            Collections.shuffle(tiles);
        } while (!isSolvable(tiles, n));
        return tiles;
    }

    private boolean isSolvable(List<Integer> tiles, int n) {
        int inversions = 0;
        for (int i = 0; i < n * n - 1; i++) {
            for (int j = i + 1; j < n * n; j++) {
                if (tiles.get(i) > tiles.get(j) && tiles.get(i) != 0 && tiles.get(j) != 0) {
                    inversions++;
                }
            }
        }
        return (n % 2 == 1) ? (inversions % 2 == 0) : (inversions % 2 == 1);
    }

    public void applyState(List<Integer> state) {
        int idx = 0;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int value = state.get(idx++);
                tiles[i][j].setTargetValue(value);
                tiles[i][j].setCurrentValue(value);
            }
        }
        repaint();
    }

    private void updateEmptyPosition() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (tiles[i][j].getCurrentValue() == 0) {
                    emptyRow = i;
                    emptyCol = j;
                    return;
                }
            }
        }
    }

    public void moveTile(int row, int col) {
        if (!isValidMove(row, col)) return;

        int temp = tiles[row][col].getCurrentValue();
        tiles[row][col].setCurrentValue(0);
        tiles[emptyRow][emptyCol].setCurrentValue(temp);

        emptyRow = row;
        emptyCol = col;
        stepCount++;
        stepLabel.setText("Steps: " + stepCount);
        repaint();
        checkWin();
    }

    private boolean isValidMove(int row, int col) {
        return (row == emptyRow && Math.abs(col - emptyCol) == 1) ||
                (col == emptyCol && Math.abs(row - emptyRow) == 1);
    }

    private void checkWin() {
        boolean isWin = true;
        int expected = 1;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int val = tiles[i][j].getCurrentValue();
                if (i == size - 1 && j == size - 1) {
                    if (val != 0) isWin = false;
                } else if (val != expected++) {
                    isWin = false;
                }
            }
        }

        if (isWin) {
            Timer timer = new Timer(100, null);
            timer.addActionListener(e -> {
                JOptionPane.showMessageDialog(this,
                        "<html>" +
                                "<h1 style='font-size:48px; color:#FFD700'>🏆 SELAMAT! 🏆</h1>" +
                                "<h2 style='color:#4CAF50'>Puzzle " + size + "x" + size + " Selesai!</h2>" +
                                "<p style='font-size:28px; color:#FF9800'>⭐ " + stepCount + " Langkah ⭐</p>" +
                                "</html>",
                        "🎉 VICTORY! 🎉", JOptionPane.INFORMATION_MESSAGE);
                timer.stop();
            });
            timer.start();
        }
    }

    private void autoSolve() {
        new Thread(() -> {
            SwingUtilities.invokeLater(() -> stepLabel.setText("Solving... 🤖"));

            PuzzleSolver solver = new PuzzleSolver(tiles, size);
            List<int[]> solution = solver.solveStepByStep();

            SwingUtilities.invokeLater(() -> {
                if (solution.isEmpty()) {
                    stepLabel.setText("");
                } else {
                    stepCount = 0;
                    animateSolution(solution);
                }
            });
        }).start();
    }

    private void animateSolution(List<int[]> solution) {
        AtomicInteger currentStep = new AtomicInteger(0);
        Timer timer = new Timer(200, e -> {
            if (solution.isEmpty()) {
                ((Timer)e.getSource()).stop();
                stepLabel.setText("");
                checkWin();
                return;
            }
            int[] move = solution.remove(0);
            moveTile(move[0], move[1]);
            currentStep.incrementAndGet();
            stepLabel.setText("Auto-solving... (" + currentStep.get() + ")");
        });
        timer.start();
    }

    public void resetGame() {
        stepCount = 0;
        stepLabel.setText("Steps: 0");
        generateSolvablePuzzle();
    }

    public int getStepCount() {
        return stepCount;
    }

    public void startGame() {
        if (tiles == null) {
            System.err.println();
            return;
        }

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                final int finalI = i;
                final int finalJ = j;
                tiles[i][j].addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        moveTile(finalI, finalJ);
                    }
                });
            }
        }
        System.out.println("Mouse listeners activated for " + size + "x" + size + " puzzle!");
    }
}
