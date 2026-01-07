package com.example.perm.repo;

import com.example.perm.entity.StaffMoveHistoryEntity;
import com.example.perm.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StaffMoveHistoryRepository extends JpaRepository<StaffMoveHistoryEntity, String> {
    List<StaffMoveHistoryEntity> findByUserOrderByCreateTimeDesc(UserEntity user);
}

