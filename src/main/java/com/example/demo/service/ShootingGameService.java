package com.example.demo.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class ShootingGameService implements GameService {

    private static final int GAME_DURATION = 60;     // 游戏时长60秒
    private static final int MAX_ENEMIES = 10;       // 最大敌人数（增加）
    private static final int ENEMY_SPAWN_RATE = 400; // 敌人生成间隔（加快到0.4秒）
    private static final int SPAWN_COUNT_PER_BATCH = 2; // 每次生成的敌人数量
    private static final int PLAYER_MAX_HEALTH = 100; // 玩家最大血量
    private static final int ENEMY_DAMAGE = 10;      // 敌人攻击伤害
    private static final double ENEMY_SPEED = 0.15;  // 敌人移动速度（较慢）

    @Override
    public String getGameType() {
        return "SHOOTING";
    }

    @Override
    public Map<String, Object> startNewGame() {
        return startNewGame(null);
    }
    
    /**
     * 开始新游戏，支持自定义敌人名称
     */
    public Map<String, Object> startNewGame(String enemyName) {
        List<Map<String, Object>> enemies = new ArrayList<>();
        
        Map<String, Object> gameState = new HashMap<>();
        gameState.put("enemies", enemies);
        gameState.put("score", 0);
        gameState.put("timeLeft", GAME_DURATION);
        gameState.put("gameOver", false);
        gameState.put("hits", 0);
        gameState.put("misses", 0);
        gameState.put("lastSpawnTime", System.currentTimeMillis());
        gameState.put("playerHealth", PLAYER_MAX_HEALTH);  // 玩家血量
        gameState.put("maxHealth", PLAYER_MAX_HEALTH);      // 最大血量
        gameState.put("damageTaken", 0);                    // 受到的总伤害
        gameState.put("lastUpdateTime", System.currentTimeMillis()); // 上次更新时间
        gameState.put("enemyName", enemyName != null && !enemyName.isEmpty() ? enemyName : "小怪"); // 敌人名称
        
        return gameState;
    }

    @Override
    public Map<String, Object> makeMove(Map<String, Object> gameState, Map<String, Object> move) {
        if ((Boolean) gameState.get("gameOver")) {
            return gameState;
        }

        // 处理射击
        if (move.containsKey("targetX") && move.containsKey("targetY")) {
            double targetX = ((Number) move.get("targetX")).doubleValue();
            double targetY = ((Number) move.get("targetY")).doubleValue();
            
            gameState = handleShoot(gameState, targetX, targetY);
        }

        // 更新敌人位置并检测碰撞
        gameState = updateEnemies(gameState);
        
        // 更新时间（基于真实时间差）
        gameState = updateTime(gameState);
        
        // 生成新敌人（基于时间间隔，确保即使没有射击也会生成）
        gameState = spawnEnemies(gameState);
        
        // 检查玩家是否死亡
        checkPlayerDeath(gameState);

        return gameState;
    }

    /**
     * 处理射击
     */
    private Map<String, Object> handleShoot(Map<String, Object> gameState, double targetX, double targetY) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> enemies = (List<Map<String, Object>>) gameState.get("enemies");
        
        boolean hit = false;
        Map<String, Object> hitEnemy = null;
        Iterator<Map<String, Object>> iterator = enemies.iterator();
        
        while (iterator.hasNext()) {
            Map<String, Object> enemy = iterator.next();
            double enemyX = ((Number) enemy.get("x")).doubleValue();
            double enemyY = ((Number) enemy.get("y")).doubleValue();
            double size = ((Number) enemy.get("size")).doubleValue();
            
            // 计算距离（圆形碰撞检测）
            double distance = Math.sqrt(Math.pow(targetX - enemyX, 2) + Math.pow(targetY - enemyY, 2));
            
            if (distance <= size / 2) {
                // 击中敌人
                hitEnemy = enemy;
                hit = true;
                
                // 增加分数
                int currentScore = (Integer) gameState.get("score");
                gameState.put("score", currentScore + 10);
                
                // 增加命中数
                int hits = (Integer) gameState.get("hits");
                gameState.put("hits", hits + 1);
                
                // 标记为被击中（用于动画）
                enemy.put("hit", true);
                
                break; // 一次只能击中一个敌人
            }
        }
        
        if (hit && hitEnemy != null) {
            // 延迟移除被击中的敌人（让前端播放动画）
            String hitEnemyId = (String) hitEnemy.get("id");
            gameState.put("lastHitEnemyId", hitEnemyId);
        }
        
        if (!hit) {
            // 未命中，扣减分数
            int currentScore = (Integer) gameState.get("score");
            gameState.put("score", Math.max(0, currentScore - 5));
            
            // 增加未命中数
            int misses = (Integer) gameState.get("misses");
            gameState.put("misses", misses + 1);
        }
        
        return gameState;
    }

    /**
     * 更新敌人位置并检测与玩家的碰撞
     */
    private Map<String, Object> updateEnemies(Map<String, Object> gameState) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> enemies = (List<Map<String, Object>>) gameState.get("enemies");
        
        int playerHealth = (Integer) gameState.get("playerHealth");
        Random random = new Random();
        String lastHitEnemyId = (String) gameState.get("lastHitEnemyId");
        
        // 移除被击中的敌人（动画播放完毕后）
        if (lastHitEnemyId != null) {
            enemies.removeIf(enemy -> lastHitEnemyId.equals(enemy.get("id")) && (Boolean) enemy.getOrDefault("hit", false));
            gameState.put("lastHitEnemyId", null);
        }
        
        for (Map<String, Object> enemy : enemies) {
            double x = ((Number) enemy.get("x")).doubleValue();
            double y = ((Number) enemy.get("y")).doubleValue();
            
            // 自由移动：随机改变方向
            if (!enemy.containsKey("moveAngle")) {
                enemy.put("moveAngle", random.nextDouble() * 2 * Math.PI);
            }
            
            double angle = ((Number) enemy.get("moveAngle")).doubleValue();
            
            // 偶尔改变方向（10%概率）
            if (random.nextDouble() < 0.1) {
                angle += (random.nextDouble() - 0.5) * Math.PI / 2; // ±90度
                enemy.put("moveAngle", angle);
            }
            
            // 根据角度计算速度
            double speedX = Math.cos(angle) * ENEMY_SPEED;
            double speedY = Math.sin(angle) * ENEMY_SPEED;
            
            // 更新位置
            x += speedX;
            y += speedY;
            
            // 边界反弹
            if (x <= 0 || x >= 100) {
                angle = Math.PI - angle; // 水平反弹
                enemy.put("moveAngle", angle);
                x = Math.max(0, Math.min(100, x));
            }
            if (y <= 0 || y >= 100) {
                angle = -angle; // 垂直反弹
                enemy.put("moveAngle", angle);
                y = Math.max(0, Math.min(100, y));
            }
            
            enemy.put("x", x);
            enemy.put("y", y);
            
            // 检测与玩家碰撞（玩家在屏幕中心 50, 50）
            double playerX = 50;
            double playerY = 50;
            double distance = Math.sqrt(Math.pow(x - playerX, 2) + Math.pow(y - playerY, 2));
            double enemySize = ((Number) enemy.get("size")).doubleValue();
            
            // 如果敌人接触到玩家
            if (distance < enemySize / 2 + 3) {
                playerHealth -= ENEMY_DAMAGE;
                gameState.put("playerHealth", Math.max(0, playerHealth));
                
                // 记录受到的伤害
                int damageTaken = (Integer) gameState.get("damageTaken");
                gameState.put("damageTaken", damageTaken + ENEMY_DAMAGE);
                
                // 敌人被弹开
                angle += Math.PI; // 反向
                enemy.put("moveAngle", angle);
            }
        }
        
        return gameState;
    }

    /**
     * 生成新敌人
     */
    private Map<String, Object> spawnEnemies(Map<String, Object> gameState) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> enemies = (List<Map<String, Object>>) gameState.get("enemies");
        
        long lastSpawnTime = ((Number) gameState.get("lastSpawnTime")).longValue();
        long currentTime = System.currentTimeMillis();
        String enemyName = (String) gameState.get("enemyName");
        
        // 检查是否到达生成时间
        if (currentTime - lastSpawnTime >= ENEMY_SPAWN_RATE && enemies.size() < MAX_ENEMIES) {
            Random random = new Random();
            
            // 一次生成多个敌人
            int spawnCount = Math.min(SPAWN_COUNT_PER_BATCH, MAX_ENEMIES - enemies.size());
            
            for (int i = 0; i < spawnCount; i++) {
                Map<String, Object> newEnemy = new HashMap<>();
                
                // 在屏幕中间区域随机生成（20%-80%范围内）
                double x = 20 + random.nextDouble() * 60;  // 20-80
                double y = 20 + random.nextDouble() * 60;  // 20-80
                
                newEnemy.put("id", UUID.randomUUID().toString());
                newEnemy.put("x", x);
                newEnemy.put("y", y);
                newEnemy.put("size", 8 + random.nextDouble() * 4); // 8-12的大小
                newEnemy.put("health", 1);  // 敌人血量
                newEnemy.put("maxHealth", 1);
                newEnemy.put("moveAngle", random.nextDouble() * 2 * Math.PI); // 随机移动角度
                newEnemy.put("name", enemyName); // 敌人名称
                newEnemy.put("hit", false); // 是否被击中
                
                enemies.add(newEnemy);
            }
            
            gameState.put("lastSpawnTime", currentTime);
        }
        
        return gameState;
    }

    /**
     * 更新时间并检查游戏结束（基于真实时间差）
     */
    private Map<String, Object> updateTime(Map<String, Object> gameState) {
        long lastUpdateTime = ((Number) gameState.get("lastUpdateTime")).longValue();
        long currentTime = System.currentTimeMillis();
        
        // 计算经过的秒数
        long elapsedSeconds = (currentTime - lastUpdateTime) / 1000;
        
        if (elapsedSeconds > 0) {
            int timeLeft = (Integer) gameState.get("timeLeft");
            int newTimeLeft = Math.max(0, timeLeft - (int)elapsedSeconds);
            gameState.put("timeLeft", newTimeLeft);
            gameState.put("lastUpdateTime", currentTime);
            
            // 检查游戏结束
            if (newTimeLeft <= 0) {
                gameState.put("gameOver", true);
                gameState.put("gameOverReason", "time_up");
            }
        }
        
        return gameState;
    }
    
    /**
     * 检查玩家是否死亡
     */
    private void checkPlayerDeath(Map<String, Object> gameState) {
        int playerHealth = (Integer) gameState.get("playerHealth");
        
        if (playerHealth <= 0) {
            gameState.put("gameOver", true);
            gameState.put("gameOverReason", "player_dead");
        }
    }
}
