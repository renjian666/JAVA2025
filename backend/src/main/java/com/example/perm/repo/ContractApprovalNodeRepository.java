package com.example.perm.repo;

import com.example.perm.common.ApprovalNodeStatus;
import com.example.perm.entity.ContractApprovalNodeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContractApprovalNodeRepository extends JpaRepository<ContractApprovalNodeEntity, String> {
    List<ContractApprovalNodeEntity> findByInstance_IdOrderByOrderNoAsc(String instanceId);
    Optional<ContractApprovalNodeEntity> findByInstance_IdAndOrderNo(String instanceId, int orderNo);
    List<ContractApprovalNodeEntity> findByAssigneeIdAndStatusOrderByCreateTimeDesc(String assigneeId, ApprovalNodeStatus status);
}
