package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Pet;
import com.example.demo.repository.PetRepository;

@Service
public class PetService {

    @Autowired
    private PetRepository petRepository;

    public Optional<Pet> getPetById(Long id) {
        return petRepository.findById(id);
    }

    public Pet createPet(String name) {
        Pet pet = new Pet(name);
        return petRepository.save(pet);
    }

    /**
     * 喂食：增加饱食度和心情，获得经验值
     */
    @Transactional
    public Pet feedPet(Long id) {
        Optional<Pet> petOpt = petRepository.findById(id);
        if (petOpt.isPresent()) {
            Pet pet = petOpt.get();
            pet.setHunger(pet.getHunger() + 20);
            pet.setMood(pet.getMood() + 5);
            addExp(pet, 10); // 喂食获得10经验
            pet.setLastInteractionTime(LocalDateTime.now());
            return petRepository.save(pet);
        }
        return null;
    }

    /**
     * 喂水：增加口渴值和心情，获得经验值
     */
    @Transactional
    public Pet drinkWater(Long id) {
        Optional<Pet> petOpt = petRepository.findById(id);
        if (petOpt.isPresent()) {
            Pet pet = petOpt.get();
            pet.setThirst(pet.getThirst() + 20);
            pet.setMood(pet.getMood() + 5);
            addExp(pet, 10); // 喂水获得10经验
            pet.setLastInteractionTime(LocalDateTime.now());
            return petRepository.save(pet);
        }
        return null;
    }

    /**
     * 互动：增加心情值
     */
    @Transactional
    public Pet interactWithPet(Long id) {
        Optional<Pet> petOpt = petRepository.findById(id);
        if (petOpt.isPresent()) {
            Pet pet = petOpt.get();
            pet.setMood(pet.getMood() + 10);
            pet.setLastInteractionTime(LocalDateTime.now());
            return petRepository.save(pet);
        }
        return null;
    }

    /**
     * 计算状态衰减并保存
     */
    @Transactional
    public Pet calculateDecay(Pet pet) {
        if (pet == null) return null;
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime last = pet.getLastInteractionTime();
        if (last != null) {
            long hoursPassed = java.time.Duration.between(last, now).toHours();
            if (hoursPassed > 0) {
                pet.setHunger(pet.getHunger() - (int) hoursPassed * 5);
                pet.setThirst(pet.getThirst() - (int) hoursPassed * 8);
                pet.setLastInteractionTime(now);
                petRepository.save(pet);
            }
        }
        return pet;
    }

    /**
     * 增加金币
     */
    @Transactional
    public void addCoins(Long petId, int amount) {
        petRepository.findById(petId).ifPresent(pet -> {
            pet.setCoins(pet.getCoins() + amount);
            petRepository.save(pet);
        });
    }

    /**
     * 扣除金币
     */
    @Transactional
    public boolean deductCoins(Long petId, int amount) {
        Optional<Pet> petOpt = petRepository.findById(petId);
        if (petOpt.isPresent() && petOpt.get().getCoins() >= amount) {
            Pet pet = petOpt.get();
            pet.setCoins(pet.getCoins() - amount);
            petRepository.save(pet);
            return true;
        }
        return false;
    }

    /**
     * 添加经验值并检查升级
     */
    private void addExp(Pet pet, int expAmount) {
        pet.setExp(pet.getExp() + expAmount);
        
        // 检查是否升级
        while (pet.getExp() >= pet.getMaxExp()) {
            pet.setExp(pet.getExp() - pet.getMaxExp());
            pet.setLevel(pet.getLevel() + 1);
            pet.setMaxExp((int)(pet.getMaxExp() * 1.5)); // 每级所需经验增加50%
        }
    }
}
