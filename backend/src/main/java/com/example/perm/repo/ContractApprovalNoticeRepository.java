package com.example.perm.repo;

import com.example.perm.entity.ContractApprovalNoticeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContractApprovalNoticeRepository extends JpaRepository<ContractApprovalNoticeEntity, String> {
    List<ContractApprovalNoticeEntity> findByUserIdOrderByCreateTimeDesc(String userId);
    List<ContractApprovalNoticeEntity> findByUserIdAndReadFalse(String userId);
    Optional<ContractApprovalNoticeEntity> findByIdAndUserId(String id, String userId);
    List<ContractApprovalNoticeEntity> findByNodeIdAndReadFalse(String nodeId);
}
