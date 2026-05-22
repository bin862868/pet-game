package com.example.demo.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 宠物实体
 */
@Entity
@Table(name = "pets")
public class Pet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int hunger = 100;
    private int thirst = 100;
    private int mood = 50;
    private int coins = 100;
    private int level = 1;
    private int exp = 0;
    private int maxExp = 100;
    private LocalDateTime lastInteractionTime;

    public Pet() {
        this.lastInteractionTime = LocalDateTime.now();
    }

    public Pet(String name) {
        this.name = name;
        this.lastInteractionTime = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getHunger() { return hunger; }
    public void setHunger(int hunger) { this.hunger = Math.min(100, Math.max(0, hunger)); }
    public int getThirst() { return thirst; }
    public void setThirst(int thirst) { this.thirst = Math.min(100, Math.max(0, thirst)); }
    public int getMood() { return mood; }
    public void setMood(int mood) { this.mood = Math.min(100, Math.max(0, mood)); }
    public int getCoins() { return coins; }
    public void setCoins(int coins) { this.coins = Math.max(0, coins); }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = Math.max(1, level); }
    public int getExp() { return exp; }
    public void setExp(int exp) { this.exp = Math.max(0, exp); }
    public int getMaxExp() { return maxExp; }
    public void setMaxExp(int maxExp) { this.maxExp = Math.max(100, maxExp); }
    public LocalDateTime getLastInteractionTime() { return lastInteractionTime; }
    public void setLastInteractionTime(LocalDateTime lastInteractionTime) { this.lastInteractionTime = lastInteractionTime; }
}
