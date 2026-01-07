package com.example.perm.controller.admin;

import com.example.perm.common.ApiResponse;
import com.example.perm.common.Gender;
import com.example.perm.entity.OptionEntity;
import com.example.perm.entity.StaffMoveHistoryEntity;
import com.example.perm.repo.OptionRepository;
import com.example.perm.repo.StaffMoveHistoryRepository;
import com.example.perm.repo.UserRepository;
import com.example.perm.util.IdCardUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/crm/staffs")
public class AdminStaffController {
    private final UserRepository userRepository;
    private final OptionRepository optionRepository;
    private final StaffMoveHistoryRepository staffMoveHistoryRepository;

    public AdminStaffController(UserRepository userRepository, OptionRepository optionRepository, StaffMoveHistoryRepository staffMoveHistoryRepository) {
        this.userRepository = userRepository;
        this.optionRepository = optionRepository;
        this.staffMoveHistoryRepository = staffMoveHistoryRepository;
    }

    @GetMapping
    @PreAuthorize("@perm.has(authentication,'crm/staff','see')")
    public ApiResponse<Object> list() {
        return ApiResponse.ok(userRepository.findAll());
    }

    @PostMapping("/upsert")
    @Transactional
    @PreAuthorize("@perm.has(authentication,'crm/staff','update')")
    public ApiResponse<Object> upsert(@RequestBody Map<String, Object> body) {
        var id = (String) body.get("id");
        var name = (String) body.get("name");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("姓名不能为空");

        var idCard = (String) body.get("idCard");
        if (idCard == null || idCard.isBlank()) throw new IllegalArgumentException("身份证号不能为空");

        var phone = (String) body.get("phone");
        if (phone == null || phone.isBlank()) throw new IllegalArgumentException("联系方式不能为空");

        com.example.perm.entity.UserEntity user;
        if (id == null || id.isBlank()) {
            if (userRepository.existsByIdCard(idCard)) {
                throw new IllegalArgumentException("身份证号已存在");
            }
            if (userRepository.existsByPhone(phone)) {
                throw new IllegalArgumentException("手机号已存在");
            }
            user = new com.example.perm.entity.UserEntity();
        } else {
            user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("人员不存在"));
            var existByIdCard = userRepository.findByIdCard(idCard).orElse(null);
            if (existByIdCard != null && !existByIdCard.getId().equals(user.getId())) {
                throw new IllegalArgumentException("身份证号已存在");
            }
            var existPhone = userRepository.findByPhone(phone).orElse(null);
            if (existPhone != null && !existPhone.getId().equals(user.getId())) throw new IllegalArgumentException("手机号已存在");
        }

        user.setName(name);
        user.setIdCard(idCard);
        user.setPhone(phone);

        var parsed = IdCardUtil.parse18(idCard);

        var genderStr = (String) body.get("gender");
        var gender = parsed.gender();
        if (genderStr != null && !genderStr.isBlank()) {
            try {
                gender = Gender.valueOf(genderStr.trim().toUpperCase());
            } catch (Exception ignored) {
            }
        }
        user.setGender(gender);

        var birthdayStr = (String) body.get("birthday");
        if (birthdayStr != null && !birthdayStr.isBlank()) {
            user.setBirthday(LocalDate.parse(birthdayStr));
        } else {
            user.setBirthday(parsed.birthday());
        }

        var postOptionId = (String) body.get("postOptionId");
        user.setPostOption(postOptionId != null && !postOptionId.isBlank() ? optionRepository.findById(postOptionId).orElse(null) : null);

        var areaOptionId = (String) body.get("areaOptionId");
        user.setAreaOption(areaOptionId != null && !areaOptionId.isBlank() ? optionRepository.findById(areaOptionId).orElse(null) : null);

        user.setStaffNo((String) body.get("staffNo"));
        user.setRemark((String) body.get("remark"));

        userRepository.save(user);
        return ApiResponse.ok();
    }

    @PostMapping("/move")
    @Transactional
    @PreAuthorize("@perm.has(authentication,'crm/staff','update')")
    public ApiResponse<Object> move(@RequestBody Map<String, Object> body) {
        var idsRaw = body.get("ids");
        if (!(idsRaw instanceof List<?> ids) || ids.isEmpty()) throw new IllegalArgumentException("ids不能为空");
        var areaId = (String) body.get("areaOptionId");
        OptionEntity area = null;
        if (areaId != null && !areaId.isBlank()) {
            area = optionRepository.findById(areaId).orElse(null);
        }
        var updated = new java.util.ArrayList<com.example.perm.entity.UserEntity>();
        var histories = new java.util.ArrayList<StaffMoveHistoryEntity>();
        for (var idObj : ids) {
            var id = idObj != null ? String.valueOf(idObj) : "";
            if (id.isBlank()) continue;
            var u = userRepository.findById(id).orElse(null);
            if (u == null) continue;
            var fromArea = u.getAreaOption();
            var toArea = area;
            var changed = (fromArea == null && toArea != null) || (fromArea != null && (toArea == null || !fromArea.getId().equals(toArea.getId())));
            if (changed) {
                var h = new StaffMoveHistoryEntity();
                h.setUser(u);
                h.setFromAreaOption(fromArea);
                h.setToAreaOption(toArea);
                histories.add(h);
            }
            u.setAreaOption(area);
            updated.add(u);
        }
        if (!updated.isEmpty()) userRepository.saveAll(updated);
        if (!histories.isEmpty()) staffMoveHistoryRepository.saveAll(histories);
        return ApiResponse.ok();
    }

    @GetMapping("/{id}/move-history")
    @PreAuthorize("@perm.has(authentication,'crm/staff','see')")
    public ApiResponse<Object> moveHistory(@PathVariable String id) {
        var user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("人员不存在"));
        return ApiResponse.ok(staffMoveHistoryRepository.findByUserOrderByCreateTimeDesc(user));
    }
}
