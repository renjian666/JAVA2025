package com.example.perm.repo;

import com.example.perm.common.ApprovalInstanceStatus;
import com.example.perm.entity.ContractApprovalInstanceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContractApprovalInstanceRepository extends JpaRepository<ContractApprovalInstanceEntity, String> {
    Optional<ContractApprovalInstanceEntity> findTopByContractIdOrderByCreateTimeDesc(String contractId);
    Optional<ContractApprovalInstanceEntity> findByContractIdAndStatus(String contractId, ApprovalInstanceStatus status);
}
