package com.example.perm.controller.admin;

import com.example.perm.common.ApiResponse;
import com.example.perm.entity.CompanyInfoAttachmentEntity;
import com.example.perm.entity.CompanyInfoEntity;
import com.example.perm.repo.CompanyInfoAttachmentRepository;
import com.example.perm.repo.CompanyInfoRepository;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/crm/company-infos")
public class AdminCompanyInfoController {
    private final CompanyInfoRepository repository;
    private final CompanyInfoAttachmentRepository attachmentRepository;

    public AdminCompanyInfoController(CompanyInfoRepository repository, CompanyInfoAttachmentRepository attachmentRepository) {
        this.repository = repository;
        this.attachmentRepository = attachmentRepository;
    }

    @GetMapping
    @PreAuthorize("@perm.has(authentication,'crm/company-info','see')")
    public ApiResponse<Object> list() {
        return ApiResponse.ok(repository.findAllByOrderByCreateTimeDesc());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@perm.has(authentication,'crm/company-info','read')")
    public ApiResponse<Object> detail(@PathVariable String id) {
        var item = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("公司信息不存在"));
        var atts = attachmentRepository.findByCompanyInfoOrderByCreateTimeDesc(item);
        return ApiResponse.ok(new Object() {
            public final CompanyInfoEntity base = item;
            public final java.util.List<CompanyInfoAttachmentEntity> attachments = atts;
        });
    }

    @PostMapping("/upsert")
    @Transactional
    @PreAuthorize("@perm.has(authentication,'crm/company-info','add') or @perm.has(authentication,'crm/company-info','update')")
    public ApiResponse<Object> upsert(@RequestBody Map<String, Object> req) {
        CompanyInfoEntity entity = (req.get("id") == null || ((String) req.get("id")).isBlank())
                ? new CompanyInfoEntity()
                : repository.findById((String) req.get("id")).orElseThrow(() -> new IllegalArgumentException("公司信息不存在"));
        entity.setTitle((String) req.get("title"));
        entity.setInfoType((String) req.get("infoType"));
        entity.setContent((String) req.get("content"));
        repository.save(entity);
        return ApiResponse.ok(entity.getId());
    }

    @PostMapping("/{id}/attachments/upload")
    @Transactional
    @PreAuthorize("@perm.has(authentication,'crm/company-info','update')")
    public ApiResponse<Object> upload(@PathVariable String id, @RequestParam("file") MultipartFile file) throws Exception {
        var item = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("公司信息不存在"));
        var root = new File("backend/uploads/company-info");
        if (!root.exists()) root.mkdirs();
        var ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
        var fname = java.util.UUID.randomUUID().toString() + (ext != null ? "." + ext : "");
        var target = new File(root, fname);
        Files.copy(file.getInputStream(), target.toPath());
        var att = new CompanyInfoAttachmentEntity();
        att.setCompanyInfo(item);
        att.setFileName(file.getOriginalFilename());
        att.setFilePath(target.getPath());
        attachmentRepository.save(att);
        return ApiResponse.ok(att.getId());
    }

    @GetMapping("/attachments/{id}/download")
    @PreAuthorize("@perm.has(authentication,'crm/company-info','read')")
    public ResponseEntity<FileSystemResource> download(@PathVariable String id) {
        var att = attachmentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("附件不存在"));
        var file = new File(att.getFilePath());
        if (!file.exists()) throw new IllegalArgumentException("文件不存在");
        var encoded = URLEncoder.encode(att.getFileName(), StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .header(HttpHeaders.CONTENT_TYPE, "application/octet-stream")
                .contentLength(file.length())
                .body(new FileSystemResource(file));
    }

    @PostMapping("/attachments/{id}/delete")
    @Transactional
    @PreAuthorize("@perm.has(authentication,'crm/company-info','update')")
    public ApiResponse<Object> deleteAttachment(@PathVariable String id) {
        attachmentRepository.deleteById(id);
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/delete")
    @Transactional
    @PreAuthorize("@perm.has(authentication,'crm/company-info','update')")
    public ApiResponse<Object> delete(@PathVariable String id) {
        var item = repository.findById(id).orElse(null);
        if (item == null) {
            return ApiResponse.ok();
        }
        var attachments = attachmentRepository.findByCompanyInfoOrderByCreateTimeDesc(item);
        for (var att : attachments) {
            var file = new File(att.getFilePath());
            try {
                Files.deleteIfExists(file.toPath());
            } catch (Exception ignored) {
                // Best-effort file cleanup; record deletion still proceeds.
            }
        }
        attachmentRepository.deleteAll(attachments);
        repository.delete(item);
        return ApiResponse.ok();
    }
}
