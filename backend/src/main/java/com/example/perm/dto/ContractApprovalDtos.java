package com.example.perm.dto;

import com.example.perm.common.ApprovalNodeStatus;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class ContractApprovalDtos {
    public record ApprovalConfig(
            List<String> areaManagers,
            List<String> deptManagers,
            List<String> leaders,
            List<String> financeLeads
    ) {
    }

    public record SubmitRequest(
            @NotBlank String contractId,
            String contractCode,
            String contractName,
            ApprovalConfig approval
    ) {
    }

    public record NoticeItem(
            String id,
            String contractId,
            String contractCode,
            String contractName,
            String nodeLabel,
            String nodeId,
            ApprovalNodeStatus nodeStatus,
            String createdAt,
            boolean read
    ) {
    }

    public record FlowItem(
            String nodeId,
            String nodeLabel,
            String assigneeId,
            String assigneeName,
            ApprovalNodeStatus status,
            String time,
            String comment
    ) {
    }

    public record ApprovalConfigResponse(
            List<String> areaManagers,
            List<String> deptManagers,
            List<String> leaders,
            List<String> financeLeads
    ) {
    }

    public record CommentRequest(String comment) {
    }
}
