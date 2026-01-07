package com.example.perm.repo;

import com.example.perm.entity.WeeklyReportEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WeeklyReportRepository extends JpaRepository<WeeklyReportEntity, String> {
    List<WeeklyReportEntity> findAllByOrderByCreateTimeDesc();
}
