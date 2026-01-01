package puzzle;

import java.util.*;

public class PuzzleSolver {
    private final int size;
    private PuzzleTile[][] tiles;

    private static class State {
        int[] board;
        int emptyPos; // index kosong (0-size*size)
        int gScore; // cost dari start
        int fScore; // total cost (g + h)
        int[] parent; // previous state untuk tracking path

        State(int[] board, int emptyPos, int gScore, int fScore, int[] parent) {
            this.board = board.clone();
            this.emptyPos = emptyPos;
            this.gScore = gScore;
            this.fScore = fScore;
            this.parent = parent != null ? parent.clone() : null;
        }
    }

    public PuzzleSolver(PuzzleTile[][] tiles, int size) {
        this.tiles = tiles;
        this.size = size;
    }

    public List<int[]> solveStepByStep() {
        int[] startState = flattenBoard();
        int[] goalState = generateGoalState();

        List<int[]> solutionPath = aStar(startState, goalState);
        if (solutionPath != null) {
            Collections.reverse(solutionPath); // Dari goal ke start
        }
        return solutionPath != null ? solutionPath : new ArrayList<>();
    }

    private int[] flattenBoard() {
        int[] flat = new int[size * size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                flat[i * size + j] = tiles[i][j].getCurrentValue();
            }
        }
        return flat;
    }

    private int[] generateGoalState() {
        int[] goal = new int[size * size];
        int value = 1;
        for (int i = 0; i < size * size; i++) {
            goal[i] = (i == size * size - 1) ? 0 : value++;
        }
        return goal;
    }

    private List<int[]> aStar(int[] start, int[] goal) {
        PriorityQueue<State> openSet = new PriorityQueue<>(
                (a, b) -> Integer.compare(a.fScore, b.fScore)
        );
        Set<String> closedSet = new HashSet<>();
        Map<String, State> cameFrom = new HashMap<>();

        int startEmpty = findEmpty(start);
        openSet.add(new State(start, startEmpty, 0, heuristic(start, goal), null));

        while (!openSet.isEmpty()) {
            State current = openSet.poll();
            String currentKey = Arrays.toString(current.board);

            if (Arrays.equals(current.board, goal)) {
                return reconstructPath(cameFrom, current);
            }

            if (closedSet.contains(currentKey)) continue;
            closedSet.add(currentKey);

            int[] moves = {-1, 1, -size, size}; // up, down, left, right
            for (int move : moves) {
                int newEmpty = current.emptyPos + move;
                if (isValidMove(current.emptyPos, newEmpty, size)) {
                    int[] neighbor = current.board.clone();
                    swap(neighbor, current.emptyPos, newEmpty);

                    String neighborKey = Arrays.toString(neighbor);
                    if (closedSet.contains(neighborKey)) continue;

                    int gScore = current.gScore + 1;
                    int hScore = heuristic(neighbor, goal);
                    int fScore = gScore + hScore;

                    State neighborState = new State(neighbor, newEmpty, gScore, fScore, current.board);
                    cameFrom.put(neighborKey, neighborState);

                    boolean better = true;
                    // Cek apakah sudah ada di openSet dengan fScore lebih baik
                    openSet.add(neighborState);
                }
            }
        }
        return null;
    }

    private boolean isValidMove(int from, int to, int size) {
        int rowFrom = from / size, colFrom = from % size;
        int rowTo = to / size, colTo = to % size;
        if (rowTo < 0 || rowTo >= size || colTo < 0 || colTo >= size) return false;
        return (rowFrom == rowTo && Math.abs(colFrom - colTo) == 1) ||
                (colFrom == colTo && Math.abs(rowFrom - rowTo) == 1);
    }

    private void swap(int[] board, int i, int j) {
        int temp = board[i];
        board[i] = board[j];
        board[j] = temp;
    }

    private int heuristic(int[] board, int[] goal) {
        int manhattan = 0;
        for (int i = 0; i < board.length; i++) {
            if (board[i] != 0) {
                int goalRow = (goal[i] - 1) / size;
                int goalCol = (goal[i] - 1) % size;
                int currRow = i / size;
                int currCol = i % size;
                manhattan += Math.abs(currRow - goalRow) + Math.abs(currCol - goalCol);
            }
        }
        return manhattan;
    }

    private int findEmpty(int[] board) {
        for (int i = 0; i < board.length; i++) {
            if (board[i] == 0) return i;
        }
        return -1;
    }

    private List<int[]> reconstructPath(Map<String, State> cameFrom, State current) {
        List<int[]> path = new ArrayList<>();
        while (current != null) {
            int[] move = {current.emptyPos / size, current.emptyPos % size};
            path.add(move);
            String parentKey = Arrays.toString(current.parent);
            current = cameFrom.get(parentKey);
        }
        return path;
    }

    public void solveDirectly() {
        int value = 1;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (i == size - 1 && j == size - 1) {
                    tiles[i][j].setCurrentValue(0);
                    tiles[i][j].setTargetValue(0);
                } else {
                    tiles[i][j].setCurrentValue(value);
                    tiles[i][j].setTargetValue(value);
                    value++;
                }
            }
        }
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                tiles[i][j].repaint();
            }
        }
        System.out.println("Puzzle solved directly!");
    }
}
