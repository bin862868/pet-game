package com.example.demo.service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class GomokuService implements GameService {

    private static final int BOARD_SIZE = 15;
    private static final int EMPTY = 0;
    private static final int BLACK = 1;
    private static final int WHITE = 2;

    @Override
    public String getGameType() {
        return "GOMOKU";
    }

    @Override
    public Map<String, Object> startNewGame() {
        int[][] board = new int[BOARD_SIZE][BOARD_SIZE];
        
        Map<String, Object> gameState = new HashMap<>();
        gameState.put("board", board);
        gameState.put("currentPlayer", BLACK);
        gameState.put("gameOver", false);
        gameState.put("winner", null);
        gameState.put("moveCount", 0);
        
        return gameState;
    }

    @Override
    public Map<String, Object> makeMove(Map<String, Object> gameState, Map<String, Object> move) {
        if ((Boolean) gameState.get("gameOver")) {
            return gameState;
        }

        int row = ((Number) move.get("row")).intValue();
        int col = ((Number) move.get("col")).intValue();
        int[][] board = (int[][]) gameState.get("board");
        int currentPlayer = (Integer) gameState.get("currentPlayer");

        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            return gameState;
        }

        if (board[row][col] != EMPTY) {
            return gameState;
        }

        board[row][col] = currentPlayer;
        gameState.put("moveCount", (Integer) gameState.get("moveCount") + 1);

        if (checkWin(board, row, col, currentPlayer)) {
            gameState.put("gameOver", true);
            gameState.put("winner", currentPlayer);
        } else {
            gameState.put("currentPlayer", currentPlayer == BLACK ? WHITE : BLACK);
        }

        return gameState;
    }

    private boolean checkWin(int[][] board, int row, int col, int player) {
        int[][] directions = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};
        
        for (int[] dir : directions) {
            int count = 1;
            count += countInDirection(board, row, col, dir[0], dir[1], player);
            count += countInDirection(board, row, col, -dir[0], -dir[1], player);
            
            if (count >= 5) {
                return true;
            }
        }
        return false;
    }

    private int countInDirection(int[][] board, int row, int col, int dx, int dy, int player) {
        int count = 0;
        int r = row + dx;
        int c = col + dy;
        
        while (r >= 0 && r < BOARD_SIZE && c >= 0 && c < BOARD_SIZE && board[r][c] == player) {
            count++;
            r += dx;
            c += dy;
        }
        return count;
    }
}
