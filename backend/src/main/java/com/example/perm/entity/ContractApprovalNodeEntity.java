package com.example.perm.entity;

import com.example.perm.common.ApprovalNodeStatus;
import com.example.perm.common.ApprovalNodeType;
import com.example.perm.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "crm_contract_approval_node")
public class ContractApprovalNodeEntity extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instance_id", nullable = false)
    private ContractApprovalInstanceEntity instance;

    @Column(name = "order_no", nullable = false)
    private int orderNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "node_type", nullable = false, length = 24)
    private ApprovalNodeType nodeType = ApprovalNodeType.DEFAULT;

    @Column(name = "node_label", nullable = false, length = 64)
    private String nodeLabel;

    @Column(name = "assignee_id", length = 36)
    private String assigneeId;

    @Column(name = "assignee_name", length = 64)
    private String assigneeName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private ApprovalNodeStatus status = ApprovalNodeStatus.WAITING;

    @Column(name = "handled_at")
    private LocalDateTime handledAt;

    @Column(name = "comment", length = 512)
    private String comment;

    public ContractApprovalInstanceEntity getInstance() {
        return instance;
    }

    public void setInstance(ContractApprovalInstanceEntity instance) {
        this.instance = instance;
    }

    public int getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(int orderNo) {
        this.orderNo = orderNo;
    }

    public ApprovalNodeType getNodeType() {
        return nodeType;
    }

    public void setNodeType(ApprovalNodeType nodeType) {
        this.nodeType = nodeType;
    }

    public String getNodeLabel() {
        return nodeLabel;
    }

    public void setNodeLabel(String nodeLabel) {
        this.nodeLabel = nodeLabel;
    }

    public String getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(String assigneeId) {
        this.assigneeId = assigneeId;
    }

    public String getAssigneeName() {
        return assigneeName;
    }

    public void setAssigneeName(String assigneeName) {
        this.assigneeName = assigneeName;
    }

    public ApprovalNodeStatus getStatus() {
        return status;
    }

    public void setStatus(ApprovalNodeStatus status) {
        this.status = status;
    }

    public LocalDateTime getHandledAt() {
        return handledAt;
    }

    public void setHandledAt(LocalDateTime handledAt) {
        this.handledAt = handledAt;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
