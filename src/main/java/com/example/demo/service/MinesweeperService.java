package com.example.demo.service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.springframework.stereotype.Service;

/**
 * 扫雷游戏逻辑服务
 */
@Service
public class MinesweeperService {

    private static final int ROWS = 16;
    private static final int COLS = 16;
    private static final int MINES = 40;

    /**
     * 初始化新游戏
     */
    public Map<String, Object> startNewGame() {
        char[][] board = new char[ROWS][COLS];
        boolean[][] revealed = new boolean[ROWS][COLS];
        boolean[][] flagged = new boolean[ROWS][COLS];
        
        for (int i = 0; i < ROWS; i++) {
            Arrays.fill(board[i], '0');
        }

        Map<String, Object> gameState = new HashMap<>();
        gameState.put("board", board);
        gameState.put("revealed", revealed);
        gameState.put("flagged", flagged);
        gameState.put("gameOver", false);
        gameState.put("won", false);
        gameState.put("firstClick", true);
        
        return gameState;
    }

    /**
     * 揭开格子
     */
    public Map<String, Object> revealCell(Map<String, Object> gameState, int r, int c) {
        if ((Boolean) gameState.get("firstClick")) {
            placeMinesAvoiding(gameState, r, c);
            gameState.put("firstClick", false);
        }

        char[][] board = (char[][]) gameState.get("board");
        boolean[][] revealed = (boolean[][]) gameState.get("revealed");
        boolean[][] flagged = (boolean[][]) gameState.get("flagged");

        if (revealed[r][c] || flagged[r][c]) return gameState;

        revealed[r][c] = true;

        if (board[r][c] == 'M') {
            handleGameOver(gameState, board, revealed);
        } else if (board[r][c] == '0') {
            expandEmptyCells(gameState, r, c);
        }

        checkWin(gameState);
        return gameState;
    }

    /**
     * 布雷（避开首次点击位置）
     */
    private void placeMinesAvoiding(Map<String, Object> gameState, int safeR, int safeC) {
        char[][] board = (char[][]) gameState.get("board");
        Set<String> minePositions = new HashSet<>();
        Random random = new Random();
        
        Set<String> safeZone = new HashSet<>();
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                safeZone.add((safeR + i) + "," + (safeC + j));
            }
        }

        while (minePositions.size() < MINES) {
            int r = random.nextInt(ROWS);
            int c = random.nextInt(COLS);
            String pos = r + "," + c;
            if (!safeZone.contains(pos) && minePositions.add(pos)) {
                board[r][c] = 'M';
            }
        }

        calculateNumbers(board);
    }

    /**
     * 计算每个格子的地雷数
     */
    private void calculateNumbers(char[][] board) {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (board[i][j] == 'M') continue;
                int count = countMines(board, i, j);
                board[i][j] = (char) ('0' + count);
            }
        }
    }

    /**
     * 统计周围地雷数
     */
    private int countMines(char[][] board, int r, int c) {
        int count = 0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int nr = r + i, nc = c + j;
                if (nr >= 0 && nr < ROWS && nc >= 0 && nc < COLS && board[nr][nc] == 'M') {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * 处理游戏失败
     */
    private void handleGameOver(Map<String, Object> gameState, char[][] board, boolean[][] revealed) {
        gameState.put("gameOver", true);
        gameState.put("won", false);
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (board[i][j] == 'M') revealed[i][j] = true;
            }
        }
    }

    /**
     * 展开空白区域
     */
    private void expandEmptyCells(Map<String, Object> gameState, int r, int c) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int nr = r + i, nc = c + j;
                if (nr >= 0 && nr < ROWS && nc >= 0 && nc < COLS) {
                    revealCell(gameState, nr, nc);
                }
            }
        }
    }

    /**
     * 检查胜利条件
     */
    private void checkWin(Map<String, Object> gameState) {
        boolean[][] revealed = (boolean[][]) gameState.get("revealed");
        char[][] board = (char[][]) gameState.get("board");
        boolean won = true;
        
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (board[i][j] != 'M' && !revealed[i][j]) {
                    won = false;
                    break;
                }
            }
        }
        
        if (won) {
            gameState.put("gameOver", true);
            gameState.put("won", true);
        }
    }
}
