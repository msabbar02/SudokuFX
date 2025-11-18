package org.example.modelo;

import java.util.Random;
import java.util.Arrays;

public class SudokuGrid {
    private int[][] solutionBoard;
    private int[][] initialBoard;
    private Random random = new Random();
    private static final int SIZE = 9;
    private static final int SUBGRID = 3;

    public SudokuGrid() {
        generatingNewGame();
    }

    public void generatingNewGame() {
        solutionBoard = new int[SIZE][SIZE];
        initialBoard = new int[SIZE][SIZE];
        fillDiagonal();
        solve(0, 0);
        for (int i = 0; i < SIZE; i++) System.arraycopy(solutionBoard[i], 0, initialBoard[i], 0, SIZE);
        int cellsToRemove = 45;
        for (int i = 0; i < cellsToRemove; i++) {
            int row = random.nextInt(SIZE);
            int col = random.nextInt(SIZE);
            if (initialBoard[row][col] != 0) initialBoard[row][col] = 0;
            else i--;
        }
    }

    private void fillDiagonal() { for (int i = 0; i < SIZE; i += SUBGRID) fillSubGrid(i, i); }

    private void fillSubGrid(int rs, int cs) {
        int num;
        for (int i = 0; i < SUBGRID; i++) {
            for (int j = 0; j < SUBGRID; j++) {
                do { num = random.nextInt(9) + 1; } while (!isSafe(rs + i, cs + j, num, solutionBoard));
                solutionBoard[rs + i][cs + j] = num;
            }
        }
    }

    private boolean solve(int r, int c) {
        if (r == SIZE - 1 && c == SIZE) return true;
        if (c == SIZE) { r++; c = 0; }
        if (solutionBoard[r][c] != 0) return solve(r, c + 1);
        for (int num = 1; num <= SIZE; num++) {
            if (isSafe(r, c, num, solutionBoard)) {
                solutionBoard[r][c] = num;
                if (solve(r, c + 1)) return true;
                solutionBoard[r][c] = 0;
            }
        }
        return false;
    }

    private boolean isSafe(int r, int c, int num, int[][] b) {
        for (int i = 0; i < SIZE; i++) if (b[r][i] == num || b[i][c] == num) return false;
        int sr = r - r % SUBGRID, sc = c - c % SUBGRID;
        for (int i = 0; i < SUBGRID; i++) for (int j = 0; j < SUBGRID; j++) if (b[sr + i][sc + j] == num) return false;
        return true;
    }

    public boolean validarSolucion(int[][] userBoard) { return Arrays.deepEquals(userBoard, solutionBoard); }
    public int[][] getInitialBoard() { return initialBoard; }
    public int[][] getSolutionBoard() { return solutionBoard; }
}