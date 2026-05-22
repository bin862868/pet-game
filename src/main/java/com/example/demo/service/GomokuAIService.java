package com.example.demo.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.springframework.stereotype.Service;

@Service
public class GomokuAIService implements GameService {

    private static final int BOARD_SIZE = 15;
    private static final int EMPTY = 0;
    private static final int BLACK = 1; // 玩家
    private static final int WHITE = 2; // AI

    @Override
    public String getGameType() {
        return "GOMOKU_AI";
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
        gameState.put("vsAI", true);
        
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

        // 玩家落子
        if (!makeMoveOnBoard(board, row, col, currentPlayer)) {
            return gameState;
        }

        gameState.put("moveCount", (Integer) gameState.get("moveCount") + 1);

        // 检查玩家是否获胜
        if (checkWin(board, row, col, currentPlayer)) {
            gameState.put("gameOver", true);
            gameState.put("winner", currentPlayer);
            return gameState;
        }

        // AI 落子
        int[] aiMove = findBestMove(board);
        if (aiMove != null) {
            makeMoveOnBoard(board, aiMove[0], aiMove[1], WHITE);
            gameState.put("moveCount", (Integer) gameState.get("moveCount") + 1);

            // 检查 AI 是否获胜
            if (checkWin(board, aiMove[0], aiMove[1], WHITE)) {
                gameState.put("gameOver", true);
                gameState.put("winner", WHITE);
                return gameState;
            }
        }

        // 切换回玩家回合
        gameState.put("currentPlayer", BLACK);
        return gameState;
    }

    private boolean makeMoveOnBoard(int[][] board, int row, int col, int player) {
        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            return false;
        }
        if (board[row][col] != EMPTY) {
            return false;
        }
        board[row][col] = player;
        return true;
    }

    /**
     * AI 寻找最佳落子位置（增强策略）
     */
    private int[] findBestMove(int[][] board) {
        // 优先检查是否能赢
        int[] winMove = findWinningMove(board, WHITE);
        if (winMove != null) return winMove;

        // 阻止玩家获胜
        int[] blockMove = findWinningMove(board, BLACK);
        if (blockMove != null) return blockMove;

        // 使用评分系统寻找最佳位置
        return findBestMoveByScore(board);
    }

    private int[] findWinningMove(int[][] board, int player) {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] == EMPTY) {
                    board[i][j] = player;
                    if (checkWin(board, i, j, player)) {
                        board[i][j] = EMPTY;
                        return new int[]{i, j};
                    }
                    board[i][j] = EMPTY;
                }
            }
        }
        return null;
    }

    /**
     * 基于评分系统寻找最佳落子位置
     */
    private int[] findBestMoveByScore(int[][] board) {
        int bestScore = Integer.MIN_VALUE;
        int[] bestMove = null;

        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] == EMPTY) {
                    // 计算该位置的总评分（AI进攻 + 防守）
                    int attackScore = evaluatePoint(board, i, j, WHITE);  // AI进攻分数
                    int defenseScore = evaluatePoint(board, i, j, BLACK); // 防守分数
                    
                    // 综合评分：防守权重略高，防止被玩家取胜
                    int totalScore = attackScore + defenseScore;
                    
                    if (totalScore > bestScore) {
                        bestScore = totalScore;
                        bestMove = new int[]{i, j};
                    }
                }
            }
        }
        
        // 如果没有找到合适的位置，返回中心点
        if (bestMove == null) {
            int center = BOARD_SIZE / 2;
            if (board[center][center] == EMPTY) {
                return new int[]{center, center};
            }
            return findRandomMove(board);
        }
        
        return bestMove;
    }

    /**
     * 评估某个位置的分数（针对指定玩家）
     */
    private int evaluatePoint(int[][] board, int row, int col, int player) {
        int totalScore = 0;
        int[][] directions = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};
        
        for (int[] dir : directions) {
            totalScore += evaluateLine(board, row, col, dir[0], dir[1], player);
        }
        
        return totalScore;
    }

    /**
     * 评估一条线上的棋型分数
     */
    private int evaluateLine(int[][] board, int row, int col, int dx, int dy, int player) {
        // 统计该方向上的连续棋子数和空格数
        int count = 1; // 包含当前假设落子点
        int emptyEnds = 0;
        
        // 正向统计
        int r = row + dx, c = col + dy;
        while (r >= 0 && r < BOARD_SIZE && c >= 0 && c < BOARD_SIZE && board[r][c] == player) {
            count++;
            r += dx;
            c += dy;
        }
        // 检查正向末端是否为空
        if (r >= 0 && r < BOARD_SIZE && c >= 0 && c < BOARD_SIZE && board[r][c] == EMPTY) {
            emptyEnds++;
        }
        
        // 反向统计
        r = row - dx;
        c = col - dy;
        while (r >= 0 && r < BOARD_SIZE && c >= 0 && c < BOARD_SIZE && board[r][c] == player) {
            count++;
            r -= dx;
            c -= dy;
        }
        // 检查反向末端是否为空
        if (r >= 0 && r < BOARD_SIZE && c >= 0 && c < BOARD_SIZE && board[r][c] == EMPTY) {
            emptyEnds++;
        }
        
        // 根据棋型和两端空格数评分
        return getPatternScore(count, emptyEnds);
    }

    /**
     * 根据棋型获取分数
     */
    private int getPatternScore(int count, int emptyEnds) {
        if (count >= 5) {
            return 100000; // 成五，必胜
        }
        
        if (count == 4) {
            if (emptyEnds == 2) {
                return 10000; // 活四，极高分
            } else if (emptyEnds == 1) {
                return 1000;  // 冲四，高分
            }
        }
        
        if (count == 3) {
            if (emptyEnds == 2) {
                return 1000;  // 活三，高分
            } else if (emptyEnds == 1) {
                return 100;   // 眠三，中等分
            }
        }
        
        if (count == 2) {
            if (emptyEnds == 2) {
                return 100;   // 活二，中等分
            } else if (emptyEnds == 1) {
                return 10;    // 眠二，低分
            }
        }
        
        if (count == 1 && emptyEnds == 2) {
            return 10;        // 活一，低分
        }
        
        return 0;
    }

    private int[] findRandomMove(int[][] board) {
        Random random = new Random();
        for (int attempts = 0; attempts < 100; attempts++) {
            int row = random.nextInt(BOARD_SIZE);
            int col = random.nextInt(BOARD_SIZE);
            if (board[row][col] == EMPTY) {
                return new int[]{row, col};
            }
        }
        // 如果找不到空位，返回第一个空位
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] == EMPTY) {
                    return new int[]{i, j};
                }
            }
        }
        return null;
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
