package com.example.perm.entity;

import com.example.perm.common.ApprovalInstanceStatus;
import com.example.perm.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "crm_contract_approval_instance")
public class ContractApprovalInstanceEntity extends BaseEntity {
    @Column(name = "contract_id", nullable = false, length = 64)
    private String contractId;

    @Column(name = "contract_code", length = 64)
    private String contractCode;

    @Column(name = "contract_name", length = 128)
    private String contractName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private ApprovalInstanceStatus status = ApprovalInstanceStatus.PENDING;

    @Column(name = "current_order")
    private Integer currentOrder;

    @Column(name = "created_by_id", length = 36)
    private String createdById;

    @Column(name = "created_by_name", length = 64)
    private String createdByName;

    public String getContractId() {
        return contractId;
    }

    public void setContractId(String contractId) {
        this.contractId = contractId;
    }

    public String getContractCode() {
        return contractCode;
    }

    public void setContractCode(String contractCode) {
        this.contractCode = contractCode;
    }

    public String getContractName() {
        return contractName;
    }

    public void setContractName(String contractName) {
        this.contractName = contractName;
    }

    public ApprovalInstanceStatus getStatus() {
        return status;
    }

    public void setStatus(ApprovalInstanceStatus status) {
        this.status = status;
    }

    public Integer getCurrentOrder() {
        return currentOrder;
    }

    public void setCurrentOrder(Integer currentOrder) {
        this.currentOrder = currentOrder;
    }

    public String getCreatedById() {
        return createdById;
    }

    public void setCreatedById(String createdById) {
        this.createdById = createdById;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }
}
