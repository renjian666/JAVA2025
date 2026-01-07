package com.example.perm.controller.admin;

import com.example.perm.common.ApiResponse;
import com.example.perm.dto.ContractDtos;
import com.example.perm.entity.ContractBasicEntity;
import com.example.perm.repo.ContractBasicRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/contracts")
public class AdminContractController {
    private final ContractBasicRepository repository;
    private final ObjectMapper objectMapper;

    public AdminContractController(ContractBasicRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @GetMapping
    @PreAuthorize("@perm.has(authentication,'crm/contract-basic','see')")
    public ApiResponse<List<ContractDtos.ContractRecord>> list() {
        var list = repository.findAllByOrderByCreateTimeDesc();
        return ApiResponse.ok(list.stream().map(this::toRecord).toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@perm.has(authentication,'crm/contract-basic','read')")
    public ApiResponse<ContractDtos.ContractRecord> detail(@PathVariable String id) {
        var entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("合同不存在"));
        return ApiResponse.ok(toRecord(entity));
    }

    @PostMapping("/upsert")
    @Transactional
    @PreAuthorize("@perm.has(authentication,'crm/contract-basic','add') or @perm.has(authentication,'crm/contract-basic','update')")
    public ApiResponse<String> upsert(@RequestBody ContractDtos.ContractRecord req) {
        if (req == null) throw new IllegalArgumentException("请求数据不能为空");
        ContractBasicEntity entity = (req.id == null || req.id.isBlank())
                ? new ContractBasicEntity()
                : repository.findById(req.id).orElseThrow(() -> new IllegalArgumentException("合同不存在"));

        entity.setCode(req.code);
        entity.setName(req.name);
        entity.setCustomerName(req.customerName);
        entity.setSignDate(parseDate(req.signDate));
        entity.setDeliveryDate(parseDate(req.deliveryDate));
        entity.setTotalPrice(req.totalPrice);
        entity.setRemark(req.remark);
        entity.setInfoJson(writeJson(req.info));
        entity.setItemsJson(writeJson(req.items));
        entity.setPaymentStagesJson(writeJson(req.paymentStages));
        entity.setApprovalJson(writeJson(req.approval));
        entity.setFlowStatusJson(writeJson(req.flowStatus));
        entity.setProgressJson(writeJson(req.progress));
        entity.setAttachmentsJson(writeJson(req.attachments));
        entity.setRatiosJson(writeJson(req.ratios));
        entity.setHandlerJson(writeJson(req.handler));
        repository.save(entity);
        return ApiResponse.ok(entity.getId());
    }

    @PostMapping("/delete")
    @Transactional
    @PreAuthorize("@perm.has(authentication,'crm/contract-basic','update')")
    public ApiResponse<Integer> delete(@RequestBody ContractDtos.DeleteRequest req) {
        if (req == null || req.ids == null || req.ids.isEmpty()) {
            return ApiResponse.ok(0);
        }
        repository.deleteAllById(req.ids);
        return ApiResponse.ok(req.ids.size());
    }

    private ContractDtos.ContractRecord toRecord(ContractBasicEntity entity) {
        var record = new ContractDtos.ContractRecord();
        record.id = entity.getId();
        record.code = entity.getCode();
        record.name = entity.getName();
        record.customerName = entity.getCustomerName();
        record.signDate = entity.getSignDate() != null ? entity.getSignDate().toString() : "";
        record.deliveryDate = entity.getDeliveryDate() != null ? entity.getDeliveryDate().toString() : "";
        record.totalPrice = entity.getTotalPrice();
        record.remark = entity.getRemark();
        record.info = readMap(entity.getInfoJson());
        record.items = readList(entity.getItemsJson());
        record.paymentStages = readList(entity.getPaymentStagesJson());
        record.approval = readMap(entity.getApprovalJson());
        record.flowStatus = readList(entity.getFlowStatusJson());
        record.progress = readMap(entity.getProgressJson());
        record.attachments = readStringList(entity.getAttachmentsJson());
        record.ratios = readList(entity.getRatiosJson());
        record.handler = readMap(entity.getHandlerJson());
        return record;
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) return null;
        return LocalDate.parse(value);
    }

    private String writeJson(Object value) {
        if (value == null) return null;
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return null;
        }
    }

    private Map<String, Object> readMap(String json) {
        if (json == null || json.isBlank()) return new HashMap<>();
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    private List<Map<String, Object>> readList(String json) {
        if (json == null || json.isBlank()) return new ArrayList<>();
        try {
            return objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {});
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private List<String> readStringList(String json) {
        if (json == null || json.isBlank()) return new ArrayList<>();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
