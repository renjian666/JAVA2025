package com.example.perm.repo;

import com.example.perm.entity.CompanyInfoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompanyInfoRepository extends JpaRepository<CompanyInfoEntity, String> {
    List<CompanyInfoEntity> findAllByOrderByCreateTimeDesc();
}
