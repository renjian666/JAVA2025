package com.example.perm.repo;

import com.example.perm.entity.CompanyInfoAttachmentEntity;
import com.example.perm.entity.CompanyInfoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompanyInfoAttachmentRepository extends JpaRepository<CompanyInfoAttachmentEntity, String> {
    List<CompanyInfoAttachmentEntity> findByCompanyInfoOrderByCreateTimeDesc(CompanyInfoEntity companyInfo);
}
