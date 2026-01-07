package com.example.perm.repo;

import com.example.perm.entity.MonthlyReportEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MonthlyReportRepository extends JpaRepository<MonthlyReportEntity, String> {
    List<MonthlyReportEntity> findAllByOrderByCreateTimeDesc();
}
