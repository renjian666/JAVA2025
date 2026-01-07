package com.example.perm.repo;

import com.example.perm.entity.DirectionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DirectionRepository extends JpaRepository<DirectionEntity, String> {
    List<DirectionEntity> findAllByOrderByCreateTimeDesc();
}
