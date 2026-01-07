package com.example.perm.service;

import com.example.perm.common.ApprovalInstanceStatus;
import com.example.perm.common.ApprovalNodeStatus;
import com.example.perm.common.ApprovalNodeType;
import com.example.perm.dto.ContractApprovalDtos;
import com.example.perm.entity.ContractApprovalInstanceEntity;
import com.example.perm.entity.ContractApprovalNodeEntity;
import com.example.perm.entity.ContractApprovalNoticeEntity;
import com.example.perm.entity.UserEntity;
import com.example.perm.repo.ContractApprovalInstanceRepository;
import com.example.perm.repo.ContractApprovalNodeRepository;
import com.example.perm.repo.ContractApprovalNoticeRepository;
import com.example.perm.repo.UserRepository;
import com.example.perm.security.AuthUserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

@Service
public class ContractApprovalService {
    private final ContractApprovalInstanceRepository instanceRepository;
    private final ContractApprovalNodeRepository nodeRepository;
    private final ContractApprovalNoticeRepository noticeRepository;
    private final UserRepository userRepository;

    public ContractApprovalService(ContractApprovalInstanceRepository instanceRepository,
                                   ContractApprovalNodeRepository nodeRepository,
                                   ContractApprovalNoticeRepository noticeRepository,
                                   UserRepository userRepository) {
        this.instanceRepository = instanceRepository;
        this.nodeRepository = nodeRepository;
        this.noticeRepository = noticeRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public String submit(ContractApprovalDtos.SubmitRequest req, AuthUserPrincipal principal) {
        if (req == null || req.contractId() == null || req.contractId().isBlank()) {
            throw new IllegalArgumentException("合同ID不能为空");
        }
        var pending = instanceRepository.findByContractIdAndStatus(req.contractId(), ApprovalInstanceStatus.PENDING);
        if (pending.isPresent()) {
            throw new IllegalArgumentException("该合同已在审批中");
        }

        var instance = new ContractApprovalInstanceEntity();
        instance.setContractId(req.contractId());
        instance.setContractCode(req.contractCode());
        instance.setContractName(req.contractName());
        instance.setStatus(ApprovalInstanceStatus.PENDING);

        if (principal != null) {
            instance.setCreatedById(principal.getUserId());
            instance.setCreatedByName(resolveUserName(principal.getUserId(), principal.getUsername()));
        }
        instanceRepository.save(instance);

        var nodes = buildNodes(instance, req.approval());
        nodeRepository.saveAll(nodes);
        var hasAssignee = nodes.stream().anyMatch(item -> item.getAssigneeId() != null && !item.getAssigneeId().isBlank());
        if (!hasAssignee) {
            instance.setStatus(ApprovalInstanceStatus.APPROVED);
            instance.setCurrentOrder(null);
            instanceRepository.save(instance);
            return instance.getId();
        }

        var first = nodes.stream()
                .min(Comparator.comparingInt(ContractApprovalNodeEntity::getOrderNo))
                .orElse(null);
        if (first != null) {
            first.setStatus(ApprovalNodeStatus.PENDING);
            nodeRepository.save(first);
            instance.setCurrentOrder(first.getOrderNo());
            instanceRepository.save(instance);
            createNotice(instance, first);
        }

        return instance.getId();
    }

    @Transactional(readOnly = true)
    public List<ContractApprovalDtos.NoticeItem> listNotices(String userId) {
        var notices = noticeRepository.findByUserIdOrderByCreateTimeDesc(userId);
        var nodeIds = notices.stream().map(ContractApprovalNoticeEntity::getNodeId).toList();
        var nodeMap = new HashMap<String, ContractApprovalNodeEntity>();
        if (!nodeIds.isEmpty()) {
            for (var node : nodeRepository.findAllById(nodeIds)) {
                nodeMap.put(node.getId(), node);
            }
        }
        var items = new ArrayList<ContractApprovalDtos.NoticeItem>();
        for (var notice : notices) {
            var node = nodeMap.get(notice.getNodeId());
            var status = node != null ? node.getStatus() : ApprovalNodeStatus.WAITING;
            items.add(new ContractApprovalDtos.NoticeItem(
                    notice.getId(),
                    notice.getContractId(),
                    notice.getContractCode(),
                    notice.getContractName(),
                    notice.getNodeLabel(),
                    notice.getNodeId(),
                    status,
                    notice.getCreateTime() != null ? notice.getCreateTime().toString() : "",
                    notice.isRead()
            ));
        }
        return items;
    }

    @Transactional
    public void markNoticeRead(String userId, String noticeId) {
        var notice = noticeRepository.findByIdAndUserId(noticeId, userId)
                .orElseThrow(() -> new IllegalArgumentException("通知不存在"));
        if (!notice.isRead()) {
            notice.setRead(true);
            noticeRepository.save(notice);
        }
    }

    @Transactional
    public void markAllRead(String userId) {
        var list = noticeRepository.findByUserIdAndReadFalse(userId);
        if (list.isEmpty()) return;
        for (var notice : list) {
            notice.setRead(true);
        }
        noticeRepository.saveAll(list);
    }

    @Transactional(readOnly = true)
    public List<ContractApprovalDtos.FlowItem> listFlow(String contractId) {
        if (contractId == null || contractId.isBlank()) {
            return List.of();
        }
        var instanceOpt = instanceRepository.findTopByContractIdOrderByCreateTimeDesc(contractId);
        if (instanceOpt.isEmpty()) {
            return List.of();
        }
        var nodes = nodeRepository.findByInstance_IdOrderByOrderNoAsc(instanceOpt.get().getId());
        var items = new ArrayList<ContractApprovalDtos.FlowItem>();
        for (var node : nodes) {
            items.add(new ContractApprovalDtos.FlowItem(
                    node.getId(),
                    node.getNodeLabel(),
                    node.getAssigneeId(),
                    node.getAssigneeName(),
                    node.getStatus(),
                    node.getHandledAt() != null ? node.getHandledAt().toString() : "",
                    node.getComment()
            ));
        }
        return items;
    }

    @Transactional(readOnly = true)
    public ContractApprovalDtos.ApprovalConfigResponse getConfig(String contractId) {
        var instanceOpt = instanceRepository.findTopByContractIdOrderByCreateTimeDesc(contractId);
        if (instanceOpt.isEmpty()) {
            return new ContractApprovalDtos.ApprovalConfigResponse(List.of(), List.of(), List.of(), List.of());
        }
        var nodes = nodeRepository.findByInstance_IdOrderByOrderNoAsc(instanceOpt.get().getId());
        var area = new ArrayList<String>();
        var dept = new ArrayList<String>();
        var leaders = new ArrayList<String>();
        var finance = new ArrayList<String>();
        for (var node : nodes) {
            if (node.getAssigneeId() == null || node.getAssigneeId().isBlank()) continue;
            if (node.getNodeType() == ApprovalNodeType.AREA_MANAGER) area.add(node.getAssigneeId());
            if (node.getNodeType() == ApprovalNodeType.DEPT_MANAGER) dept.add(node.getAssigneeId());
            if (node.getNodeType() == ApprovalNodeType.LEADER) leaders.add(node.getAssigneeId());
            if (node.getNodeType() == ApprovalNodeType.FINANCE_LEAD) finance.add(node.getAssigneeId());
        }
        return new ContractApprovalDtos.ApprovalConfigResponse(area, dept, leaders, finance);
    }

    @Transactional
    public void approveNode(String nodeId, String userId) {
        var node = requirePendingNode(nodeId, userId);
        node.setStatus(ApprovalNodeStatus.APPROVED);
        node.setHandledAt(LocalDateTime.now());
        nodeRepository.save(node);
        markNoticesReadByNode(nodeId);

        var instance = node.getInstance();
        var nextOpt = nodeRepository.findByInstance_IdAndOrderNo(instance.getId(), node.getOrderNo() + 1);
        if (nextOpt.isEmpty()) {
            instance.setStatus(ApprovalInstanceStatus.APPROVED);
            instance.setCurrentOrder(null);
            instanceRepository.save(instance);
            return;
        }
        var next = nextOpt.get();
        next.setStatus(ApprovalNodeStatus.PENDING);
        next.setHandledAt(null);
        next.setComment(null);
        nodeRepository.save(next);
        instance.setCurrentOrder(next.getOrderNo());
        instanceRepository.save(instance);
        createNotice(instance, next);
    }

    @Transactional
    public void rejectNode(String nodeId, String userId, String comment) {
        var node = requirePendingNode(nodeId, userId);
        node.setStatus(ApprovalNodeStatus.REJECTED);
        node.setHandledAt(LocalDateTime.now());
        node.setComment(comment);
        nodeRepository.save(node);
        markNoticesReadByNode(nodeId);

        var instance = node.getInstance();
        instance.setStatus(ApprovalInstanceStatus.REJECTED);
        instance.setCurrentOrder(null);
        instanceRepository.save(instance);
    }

    @Transactional
    public void returnNode(String nodeId, String userId, String comment) {
        var node = requirePendingNode(nodeId, userId);
        var instance = node.getInstance();
        if (node.getOrderNo() <= 1) {
            throw new IllegalArgumentException("当前已是第一步，无法退回");
        }
        var prev = nodeRepository.findByInstance_IdAndOrderNo(instance.getId(), node.getOrderNo() - 1)
                .orElseThrow(() -> new IllegalArgumentException("上一步节点不存在"));

        var nodes = nodeRepository.findByInstance_IdOrderByOrderNoAsc(instance.getId());
        for (var item : nodes) {
            if (item.getOrderNo() <= prev.getOrderNo()) continue;
            if (item.getId().equals(node.getId())) {
                item.setStatus(ApprovalNodeStatus.RETURNED);
                item.setHandledAt(LocalDateTime.now());
                item.setComment(comment);
            } else {
                item.setStatus(ApprovalNodeStatus.WAITING);
                item.setHandledAt(null);
                item.setComment(null);
            }
        }
        prev.setStatus(ApprovalNodeStatus.PENDING);
        prev.setHandledAt(null);
        prev.setComment(null);

        nodeRepository.saveAll(nodes);
        nodeRepository.save(prev);
        markNoticesReadByNode(nodeId);

        instance.setStatus(ApprovalInstanceStatus.PENDING);
        instance.setCurrentOrder(prev.getOrderNo());
        instanceRepository.save(instance);
        createNotice(instance, prev);
    }

    private ContractApprovalNodeEntity requirePendingNode(String nodeId, String userId) {
        var node = nodeRepository.findById(nodeId)
                .orElseThrow(() -> new IllegalArgumentException("审批节点不存在"));
        if (node.getStatus() != ApprovalNodeStatus.PENDING) {
            throw new IllegalArgumentException("该节点不是待审批状态");
        }
        if (node.getAssigneeId() == null || !node.getAssigneeId().equals(userId)) {
            throw new IllegalArgumentException("无权限处理该节点");
        }
        return node;
    }

    private String resolveUserName(String userId, String fallback) {
        if (userId == null || userId.isBlank()) return fallback;
        return userRepository.findById(userId).map(UserEntity::getName).orElse(fallback);
    }

    private List<ContractApprovalNodeEntity> buildNodes(ContractApprovalInstanceEntity instance, ContractApprovalDtos.ApprovalConfig config) {
        var nodes = new ArrayList<ContractApprovalNodeEntity>();
        var cfg = config == null
                ? new ContractApprovalDtos.ApprovalConfig(List.of(), List.of(), List.of(), List.of())
                : config;
        int order = 1;
        order = appendNodes(nodes, instance, ApprovalNodeType.AREA_MANAGER, "片区负责人", cfg.areaManagers(), order);
        order = appendNodes(nodes, instance, ApprovalNodeType.DEPT_MANAGER, "部门负责人", cfg.deptManagers(), order);
        order = appendNodes(nodes, instance, ApprovalNodeType.LEADER, "公司领导", cfg.leaders(), order);
        order = appendNodes(nodes, instance, ApprovalNodeType.FINANCE_LEAD, "财务总监", cfg.financeLeads(), order);

        if (nodes.isEmpty()) {
            var node = new ContractApprovalNodeEntity();
            node.setInstance(instance);
            node.setOrderNo(1);
            node.setNodeType(ApprovalNodeType.DEFAULT);
            node.setNodeLabel("审批人");
            node.setAssigneeId(null);
            node.setAssigneeName("-");
            node.setStatus(ApprovalNodeStatus.APPROVED);
            node.setHandledAt(LocalDateTime.now());
            nodes.add(node);
        }

        return nodes;
    }

    private int appendNodes(List<ContractApprovalNodeEntity> nodes,
                            ContractApprovalInstanceEntity instance,
                            ApprovalNodeType type,
                            String label,
                            List<String> assigneeIds,
                            int startOrder) {
        if (assigneeIds == null || assigneeIds.isEmpty()) return startOrder;
        int order = startOrder;
        for (int i = 0; i < assigneeIds.size(); i++) {
            var userId = assigneeIds.get(i);
            if (userId == null || userId.isBlank()) continue;
            var user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("审批人不存在"));
            var node = new ContractApprovalNodeEntity();
            node.setInstance(instance);
            node.setOrderNo(order++);
            node.setNodeType(type);
            node.setNodeLabel(label + (i + 1));
            node.setAssigneeId(user.getId());
            node.setAssigneeName(user.getName() != null && !user.getName().isBlank() ? user.getName() : user.getUsername());
            node.setStatus(ApprovalNodeStatus.WAITING);
            nodes.add(node);
        }
        return order;
    }

    private void createNotice(ContractApprovalInstanceEntity instance, ContractApprovalNodeEntity node) {
        if (node.getAssigneeId() == null || node.getAssigneeId().isBlank()) return;
        var notice = new ContractApprovalNoticeEntity();
        notice.setUserId(node.getAssigneeId());
        notice.setInstanceId(instance.getId());
        notice.setNodeId(node.getId());
        notice.setContractId(instance.getContractId());
        notice.setContractCode(instance.getContractCode());
        notice.setContractName(instance.getContractName());
        notice.setNodeLabel(node.getNodeLabel());
        notice.setTitle("合同审批待处理");
        notice.setContent("合同需要您审批：" + safe(instance.getContractCode()) + " " + safe(instance.getContractName()));
        notice.setRead(false);
        noticeRepository.save(notice);
    }

    private void markNoticesReadByNode(String nodeId) {
        var list = noticeRepository.findByNodeIdAndReadFalse(nodeId);
        if (list.isEmpty()) return;
        for (var notice : list) {
            notice.setRead(true);
        }
        noticeRepository.saveAll(list);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
