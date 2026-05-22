package com.example.demo.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.springframework.stereotype.Service;

@Service
public class SnakeService implements GameService {

    private static final int GRID_SIZE = 20;
    private static final String UP = "UP";
    private static final String DOWN = "DOWN";
    private static final String LEFT = "LEFT";
    private static final String RIGHT = "RIGHT";

    @Override
    public String getGameType() {
        return "SNAKE";
    }

    @Override
    public Map<String, Object> startNewGame() {
        List<int[]> snake = new ArrayList<>();
        snake.add(new int[]{GRID_SIZE / 2, GRID_SIZE / 2});
        
        Map<String, Object> gameState = new HashMap<>();
        gameState.put("snake", snake);
        gameState.put("direction", RIGHT);
        gameState.put("food", generateFood(snake));
        gameState.put("score", 0);
        gameState.put("gameOver", false);
        gameState.put("gridSize", GRID_SIZE);
        
        return gameState;
    }

    @Override
    public Map<String, Object> makeMove(Map<String, Object> gameState, Map<String, Object> move) {
        if ((Boolean) gameState.get("gameOver")) {
            return gameState;
        }

        String newDirection = (String) move.get("direction");
        if (newDirection != null && !isOppositeDirection((String) gameState.get("direction"), newDirection)) {
            gameState.put("direction", newDirection);
        }

        List<int[]> snake = (List<int[]>) gameState.get("snake");
        String direction = (String) gameState.get("direction");
        int[] head = snake.get(0);
        int[] newHead = calculateNewHead(head, direction);

        if (isCollision(newHead, snake, GRID_SIZE)) {
            gameState.put("gameOver", true);
            return gameState;
        }

        List<int[]> newSnake = new ArrayList<>();
        newSnake.add(newHead);
        newSnake.addAll(snake);

        int[] food = (int[]) gameState.get("food");
        if (newHead[0] == food[0] && newHead[1] == food[1]) {
            gameState.put("score", (Integer) gameState.get("score") + 10);
            gameState.put("food", generateFood(newSnake));
        } else {
            newSnake.remove(newSnake.size() - 1);
        }

        gameState.put("snake", newSnake);
        return gameState;
    }

    private int[] calculateNewHead(int[] head, String direction) {
        int[] newHead = new int[]{head[0], head[1]};
        switch (direction) {
            case UP: newHead[1]--; break;
            case DOWN: newHead[1]++; break;
            case LEFT: newHead[0]--; break;
            case RIGHT: newHead[0]++; break;
        }
        return newHead;
    }

    private boolean isOppositeDirection(String current, String newDir) {
        return (UP.equals(current) && DOWN.equals(newDir)) ||
               (DOWN.equals(current) && UP.equals(newDir)) ||
               (LEFT.equals(current) && RIGHT.equals(newDir)) ||
               (RIGHT.equals(current) && LEFT.equals(newDir));
    }

    private boolean isCollision(int[] head, List<int[]> snake, int gridSize) {
        if (head[0] < 0 || head[0] >= gridSize || head[1] < 0 || head[1] >= gridSize) {
            return true;
        }
        for (int i = 0; i < snake.size() - 1; i++) {
            int[] segment = snake.get(i);
            if (segment[0] == head[0] && segment[1] == head[1]) {
                return true;
            }
        }
        return false;
    }

    private int[] generateFood(List<int[]> snake) {
        Random random = new Random();
        int[] food;
        do {
            food = new int[]{random.nextInt(GRID_SIZE), random.nextInt(GRID_SIZE)};
        } while (contains(snake, food));
        return food;
    }

    private boolean contains(List<int[]> snake, int[] position) {
        for (int[] segment : snake) {
            if (segment[0] == position[0] && segment[1] == position[1]) {
                return true;
            }
        }
        return false;
    }
}
