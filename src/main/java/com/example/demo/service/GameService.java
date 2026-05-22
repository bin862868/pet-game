package com.example.demo.service;

import java.util.Map;

/**
 * 游戏服务接口
 */
public interface GameService {
    
    /**
     * 开始新游戏
     */
    Map<String, Object> startNewGame();
    
    /**
     * 执行游戏操作
     */
    Map<String, Object> makeMove(Map<String, Object> gameState, Map<String, Object> move);
    
    /**
     * 获取游戏类型
     */
    String getGameType();
}
