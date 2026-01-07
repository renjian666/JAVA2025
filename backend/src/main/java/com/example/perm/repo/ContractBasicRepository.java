package com.example.perm.repo;

import com.example.perm.entity.ContractBasicEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContractBasicRepository extends JpaRepository<ContractBasicEntity, String> {
    List<ContractBasicEntity> findAllByOrderByCreateTimeDesc();
}
