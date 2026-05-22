package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Pet;

/**
 * 宠物数据访问层
 */
@Repository
public interface PetRepository extends JpaRepository<Pet, Long> {
}
