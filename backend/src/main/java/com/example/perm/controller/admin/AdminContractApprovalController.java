package com.example.perm.controller.admin;

import com.example.perm.common.ApiResponse;
import com.example.perm.dto.ContractApprovalDtos;
import com.example.perm.security.AuthUserPrincipal;
import com.example.perm.service.ContractApprovalService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/contract-approvals")
public class AdminContractApprovalController {
    private final ContractApprovalService contractApprovalService;

    public AdminContractApprovalController(ContractApprovalService contractApprovalService) {
        this.contractApprovalService = contractApprovalService;
    }

    @PostMapping("/submit")
    @PreAuthorize("@perm.has(authentication,'crm/contract-basic','update')")
    public ApiResponse<Object> submit(@Valid @RequestBody ContractApprovalDtos.SubmitRequest req, Authentication authentication) {
        var principal = requirePrincipal(authentication);
        var id = contractApprovalService.submit(req, principal);
        return ApiResponse.ok(id);
    }

    @GetMapping("/config")
    @PreAuthorize("@perm.has(authentication,'crm/contract-basic','read')")
    public ApiResponse<ContractApprovalDtos.ApprovalConfigResponse> config(@RequestParam String contractId) {
        return ApiResponse.ok(contractApprovalService.getConfig(contractId));
    }

    @GetMapping("/flow")
    @PreAuthorize("@perm.has(authentication,'crm/contract-basic','read')")
    public ApiResponse<List<ContractApprovalDtos.FlowItem>> flow(@RequestParam String contractId) {
        return ApiResponse.ok(contractApprovalService.listFlow(contractId));
    }

    @GetMapping("/notices")
    @PreAuthorize("@perm.has(authentication,'crm/contract-approval-notice','see')")
    public ApiResponse<List<ContractApprovalDtos.NoticeItem>> notices(Authentication authentication) {
        var userId = currentUserId(authentication);
        return ApiResponse.ok(contractApprovalService.listNotices(userId));
    }

    @PostMapping("/notices/{id}/read")
    @PreAuthorize("@perm.has(authentication,'crm/contract-approval-notice','see')")
    public ApiResponse<Object> read(@PathVariable String id, Authentication authentication) {
        contractApprovalService.markNoticeRead(currentUserId(authentication), id);
        return ApiResponse.ok();
    }

    @PostMapping("/notices/read-all")
    @PreAuthorize("@perm.has(authentication,'crm/contract-approval-notice','see')")
    public ApiResponse<Object> readAll(Authentication authentication) {
        contractApprovalService.markAllRead(currentUserId(authentication));
        return ApiResponse.ok();
    }

    @PostMapping("/nodes/{id}/approve")
    @PreAuthorize("@perm.has(authentication,'crm/contract-approval-notice','see')")
    public ApiResponse<Object> approve(@PathVariable String id, Authentication authentication) {
        contractApprovalService.approveNode(id, currentUserId(authentication));
        return ApiResponse.ok();
    }

    @PostMapping("/nodes/{id}/reject")
    @PreAuthorize("@perm.has(authentication,'crm/contract-approval-notice','see')")
    public ApiResponse<Object> reject(@PathVariable String id,
                                      @RequestBody(required = false) ContractApprovalDtos.CommentRequest req,
                                      Authentication authentication) {
        contractApprovalService.rejectNode(id, currentUserId(authentication), req == null ? null : req.comment());
        return ApiResponse.ok();
    }

    @PostMapping("/nodes/{id}/return")
    @PreAuthorize("@perm.has(authentication,'crm/contract-approval-notice','see')")
    public ApiResponse<Object> doReturn(@PathVariable String id,
                                        @RequestBody(required = false) ContractApprovalDtos.CommentRequest req,
                                        Authentication authentication) {
        contractApprovalService.returnNode(id, currentUserId(authentication), req == null ? null : req.comment());
        return ApiResponse.ok();
    }

    private static String currentUserId(Authentication authentication) {
        var principal = requirePrincipal(authentication);
        return principal.getUserId();
    }

    private static AuthUserPrincipal requirePrincipal(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthUserPrincipal principal)) {
            throw new IllegalArgumentException("未登录");
        }
        return principal;
    }
}
