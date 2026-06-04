package com.example.demo.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.common.Result;
import com.example.demo.model.GameType;
import com.example.demo.model.Pet;
import com.example.demo.repository.PetRepository;
import com.example.demo.service.GomokuAIService;
import com.example.demo.service.GomokuService;
import com.example.demo.service.MinesweeperService;
import com.example.demo.service.PetService;
import com.example.demo.service.ShootingGameService;
import com.example.demo.service.SnakeService;

@RestController
@RequestMapping("/api/pet")
public class GameController {

    @Autowired
    private PetService petService;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private MinesweeperService minesweeperService;

    @Autowired
    private GomokuService gomokuService;

    @Autowired
    private GomokuAIService gomokuAIService;

    @Autowired
    private SnakeService snakeService;

    @Autowired
    private ShootingGameService shootingGameService;

    private final Map<Long, Map<String, Object>> gameSessions = new HashMap<>();

    /**
     * 创建宠物
     */
    @PostMapping("/create")
    public Result<Pet> createPet(@RequestBody Map<String, String> request) {
        String name = request.getOrDefault("name", "小宠物");
        Pet pet = petService.createPet(name);
        return Result.success(pet);
    }

    /**
     * 获取宠物信息
     */
    @GetMapping("/{id}")
    public Result<Pet> getPet(@PathVariable Long id) {
        Optional<Pet> petOpt = petService.getPetById(id);
        if (petOpt.isPresent()) {
            Pet pet = petService.calculateDecay(petOpt.get());
            return Result.success(pet);
        }
        return Result.error(404, "宠物不存在");
    }

    /**
     * 喂食
     */
    @PostMapping("/{id}/feed")
    public Result<Pet> feedPet(@PathVariable Long id) {
        Optional<Pet> petOpt = petService.getPetById(id);
        if (!petOpt.isPresent()) {
            return Result.error(404, "宠物不存在");
        }

        Pet pet = petOpt.get();
        if (pet.getCoins() < 20) {
            return Result.error(400, "金币不足！去玩扫雷赚金币吧");
        }

        boolean deducted = petService.deductCoins(id, 20);
        if (!deducted) {
            return Result.error(400, "金币扣除失败");
        }

        Pet updatedPet = petService.feedPet(id);
        return Result.success(updatedPet);
    }

    /**
     * 喂水
     */
    @PostMapping("/{id}/drink")
    public Result<Pet> drinkWater(@PathVariable Long id) {
        Optional<Pet> petOpt = petService.getPetById(id);
        if (!petOpt.isPresent()) {
            return Result.error(404, "宠物不存在");
        }

        Pet pet = petOpt.get();
        if (pet.getCoins() < 20) {
            return Result.error(400, "金币不足！去玩扫雷赚金币吧");
        }

        boolean deducted = petService.deductCoins(id, 20);
        if (!deducted) {
            return Result.error(400, "金币扣除失败");
        }

        Pet updatedPet = petService.drinkWater(id);
        return Result.success(updatedPet);
    }

    /**
     * 互动
     */
    @PostMapping("/{id}/interact")
    public Result<Pet> interactWithPet(@PathVariable Long id) {
        Pet pet = petService.interactWithPet(id);
        if (pet != null) {
            return Result.success(pet);
        }
        return Result.error(404, "宠物不存在");
    }

    /**
     * 开始扫雷游戏
     */
    @PostMapping("/minesweeper/start")
    public Result<Map<String, Object>> startMinesweeper(@RequestBody Map<String, Object> request) {
        Long petId = ((Number) request.get("petId")).longValue();
        Map<String, Object> gameState = minesweeperService.startNewGame();
        gameSessions.put(petId, gameState);
        return Result.success(gameState);
    }

    /**
     * 揭开格子或一键通关
     */
    @PostMapping("/minesweeper/reveal")
    public Result<Map<String, Object>> revealMine(@RequestBody Map<String, Object> request) {
        Long petId = ((Number) request.get("petId")).longValue();
        int r = ((Number) request.get("row")).intValue();
        int c = ((Number) request.get("col")).intValue();

        // 一键通关
        if (r == -1 && c == -1) {
            return handleInstantWin(petId);
        }

        // 正常揭开格子
        return handleRevealCell(petId, r, c);
    }

    /**
     * 处理一键通关
     */
    private Result<Map<String, Object>> handleInstantWin(Long petId) {
        Optional<Pet> petOpt = petService.getPetById(petId);
        if (!petOpt.isPresent()) {
            return Result.error(404, "宠物不存在");
        }

        petService.addCoins(petId, 40);
        Pet pet = petOpt.get();
        
        Map<String, Object> result = new HashMap<>();
        result.put("message", "一键通关成功");
        result.put("coinsEarned", 40);
        result.put("currentCoins", pet.getCoins() + 40);
        return Result.success(result);
    }

    /**
     * 处理揭开格子
     */
    private Result<Map<String, Object>> handleRevealCell(Long petId, int r, int c) {
        Map<String, Object> gameState = gameSessions.get(petId);
        if (gameState == null) {
            return Result.error(404, "游戏未开始");
        }

        gameState = minesweeperService.revealCell(gameState, r, c);
        gameSessions.put(petId, gameState);

        Map<String, Object> resultData = new HashMap<>();
        resultData.putAll(gameState);

        // 胜利奖励
        if ((Boolean) gameState.get("won")) {
            petService.addCoins(petId, 40);
            Optional<Pet> petOpt = petService.getPetById(petId);
            petOpt.ifPresent(pet -> {
                resultData.put("coinsEarned", 40);
                resultData.put("currentCoins", pet.getCoins());
            });
        }

        return Result.success(resultData);
    }

    /**
     * 开始指定类型的游戏
     */
    @PostMapping("/game/start")
    public Result<Map<String, Object>> startGame(@RequestBody Map<String, Object> request) {
        Long petId = ((Number) request.get("petId")).longValue();
        String gameType = (String) request.get("gameType");
        String enemyName = (String) request.get("enemyName"); // 敌人名称
        
        Map<String, Object> gameState;
        switch (gameType) {
            case "GOMOKU_AI":
                gameState = gomokuAIService.startNewGame();
                break;
            case "GOMOKU":
                gameState = gomokuService.startNewGame();
                break;
            case "SNAKE":
                gameState = snakeService.startNewGame();
                break;
            case "SHOOTING":
                gameState = shootingGameService.startNewGame(enemyName);
                break;
            case "MINESWEEPER":
            default:
                gameState = minesweeperService.startNewGame();
                break;
        }
        
        gameSessions.put(petId, gameState);
        return Result.success(gameState);
    }

    /**
     * 执行游戏操作
     */
    @PostMapping("/game/move")
    public Result<Map<String, Object>> makeMove(@RequestBody Map<String, Object> request) {
        Long petId = ((Number) request.get("petId")).longValue();
        String gameType = (String) request.get("gameType");
        
        Map<String, Object> gameState = gameSessions.get(petId);
        if (gameState == null) {
            return Result.error(404, "游戏未开始");
        }

        Map<String, Object> move = new HashMap<>();
        move.put("row", request.get("row"));
        move.put("col", request.get("col"));
        move.put("direction", request.get("direction"));
        move.put("targetX", request.get("targetX"));
        move.put("targetY", request.get("targetY"));

        switch (gameType) {
            case "GOMOKU_AI":
            case "GOMOKU":
                gameState = gameType.equals("GOMOKU_AI") ? 
                    gomokuAIService.makeMove(gameState, move) : 
                    gomokuService.makeMove(gameState, move);
                break;
            case "SNAKE":
                gameState = snakeService.makeMove(gameState, move);
                break;
            case "SHOOTING":
                gameState = shootingGameService.makeMove(gameState, move);
                break;
            case "MINESWEEPER":
            default:
                int r = request.get("row") != null ? ((Number) request.get("row")).intValue() : -1;
                int c = request.get("col") != null ? ((Number) request.get("col")).intValue() : -1;
                if (r == -1 && c == -1) {
                    return handleInstantWin(petId);
                }
                gameState = minesweeperService.revealCell(gameState, r, c);
                break;
        }

        gameSessions.put(petId, gameState);

        Map<String, Object> resultData = new HashMap<>();
        resultData.putAll(gameState);

        // 检查胜利并给予奖励
        boolean won = (Boolean) gameState.getOrDefault("won", false);
        boolean gameOver = (Boolean) gameState.getOrDefault("gameOver", false);
        
        if (won || (gameOver && !"MINESWEEPER".equals(gameType))) {
            int reward = getRewardForGameType(gameType);
            petService.addCoins(petId, reward);
            Optional<Pet> petOpt = petService.getPetById(petId);
            petOpt.ifPresent(pet -> {
                resultData.put("coinsEarned", reward);
                resultData.put("currentCoins", pet.getCoins());
            });
        }

        return Result.success(resultData);
    }

    private int getRewardForGameType(String gameType) {
        switch (gameType) {
            case "GOMOKU": return GameType.GOMOKU.getRewardCoins();
            case "SNAKE": return GameType.SNAKE.getRewardCoins();
            case "SHOOTING": return GameType.SHOOTING.getRewardCoins();
            case "MINESWEEPER": default: return GameType.MINESWEEPER.getRewardCoins();
        }
    }
}
