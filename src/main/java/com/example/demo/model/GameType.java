package com.example.demo.model;

/**
 * 游戏类型枚举
 */
public enum GameType {
    MINESWEEPER("扫雷", 40),
    GOMOKU("五子棋", 50),
    SNAKE("贪吃蛇", 30),
    SHOOTING("射击游戏", 60);

    private final String name;
    private final int rewardCoins;

    GameType(String name, int rewardCoins) {
        this.name = name;
        this.rewardCoins = rewardCoins;
    }

    public String getName() {
        return name;
    }

    public int getRewardCoins() {
        return rewardCoins;
    }
}
