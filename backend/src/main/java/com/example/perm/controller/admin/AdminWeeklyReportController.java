package com.example.perm.controller.admin;

import com.example.perm.common.ApiResponse;
import com.example.perm.entity.WeeklyReportEntity;
import com.example.perm.repo.UserRepository;
import com.example.perm.repo.WeeklyReportRepository;
import com.example.perm.security.AuthUserPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/daily/weekly-reports")
public class AdminWeeklyReportController {
    private final WeeklyReportRepository repository;
    private final UserRepository userRepository;
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public AdminWeeklyReportController(WeeklyReportRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @GetMapping
    @PreAuthorize("@perm.has(authentication,'daily/weekly-report','see')")
    public ApiResponse<Object> list() {
        return ApiResponse.ok(repository.findAllByOrderByCreateTimeDesc());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@perm.has(authentication,'daily/weekly-report','read')")
    public ApiResponse<Object> detail(@PathVariable String id) {
        var item = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("周报不存在"));
        return ApiResponse.ok(item);
    }

    @PostMapping("/upsert")
    @Transactional
    @PreAuthorize("@perm.has(authentication,'daily/weekly-report','add') or @perm.has(authentication,'daily/weekly-report','update')")
    public ApiResponse<Object> upsert(@RequestBody Map<String, Object> req, Authentication authentication) {
        WeeklyReportEntity entity = (req.get("id") == null || ((String) req.get("id")).isBlank())
                ? new WeeklyReportEntity()
                : repository.findById((String) req.get("id")).orElseThrow(() -> new IllegalArgumentException("周报不存在"));        if (entity.getUser() == null) {
            var userId = currentUserId(authentication);
            var user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("?????"));
            entity.setUser(user);
        }
        entity.setReportName((String) req.get("reportName"));
        entity.setReportTime(parseDateTime((String) req.get("reportTime")));
        entity.setContent((String) req.get("content"));
        entity.setRemark((String) req.get("remark"));
        if (req.get("status") instanceof String status && !status.isBlank()) {
            entity.setStatus(status);
        }
        repository.save(entity);
        return ApiResponse.ok(entity.getId());
    }

    @PostMapping("/{id}/submit")
    @Transactional
    @PreAuthorize("@perm.has(authentication,'daily/weekly-report','update')")
    public ApiResponse<Object> submit(@PathVariable String id) {
        var entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("周报不存在"));
        entity.setStatus("SUBMITTED");
        repository.save(entity);
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/delete")
    @Transactional
    @PreAuthorize("@perm.has(authentication,'daily/weekly-report','update')")
    public ApiResponse<Object> delete(@PathVariable String id) {
        repository.deleteById(id);
        return ApiResponse.ok();
    }

    private static String currentUserId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthUserPrincipal principal)) {
            throw new IllegalArgumentException("未登录");
        }
        return principal.getUserId();
    }

    private static LocalDateTime parseDateTime(String text) {
        if (text == null || text.isBlank()) return null;
        if (text.contains("T")) {
            return LocalDateTime.parse(text);
        }
        return LocalDateTime.parse(text, DT_FMT);
    }
}
