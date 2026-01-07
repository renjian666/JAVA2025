package com.example.perm.controller.admin;

import com.example.perm.common.ApiResponse;
import com.example.perm.common.UserStatus;
import com.example.perm.repo.OptionRepository;
import com.example.perm.repo.RoleRepository;
import com.example.perm.repo.UserRepository;
import com.example.perm.util.IdCardUtil;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final OptionRepository optionRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserController(UserRepository userRepository, RoleRepository roleRepository, OptionRepository optionRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.optionRepository = optionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/pending")
    @PreAuthorize("@perm.has(authentication,'au/user','read')")
    public ApiResponse<Object> pending() {
        return ApiResponse.ok(userRepository.findByStatusOrderByCreateTimeDesc(UserStatus.PENDING));
    }

    @GetMapping
    @PreAuthorize("@perm.has(authentication,'au/user','read')")
    public ApiResponse<Object> list() {
        return ApiResponse.ok(userRepository.findAllByOrderByCreateTimeDesc());
    }

    @PostMapping("/{id}/approve")
    @Transactional
    @PreAuthorize("@perm.has(authentication,'au/user','update')")
    public ApiResponse<Object> approve(@PathVariable String id, @RequestParam(required = false) String roleId) {
        var user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        if (user.getStatus() != UserStatus.PENDING) {
            throw new IllegalArgumentException("用户状态不允许审核");
        }
        user.setUsername(user.getPhone());
        user.setPassword(passwordEncoder.encode("123456"));
        if (roleId != null && !roleId.isBlank()) {
            user.setRole(roleRepository.findById(roleId).orElseThrow(() -> new IllegalArgumentException("角色不存在")));
        } else {
            user.setRole(roleRepository.findByRoleName("USER").orElseThrow(() -> new IllegalArgumentException("默认角色USER不存在")));
        }
        user.setStatus(UserStatus.ACTIVE);
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/reset-password")
    @Transactional
    @PreAuthorize("@perm.has(authentication,'au/user','update')")
    public ApiResponse<Object> resetPassword(@PathVariable String id) {
        var user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        user.setPassword(passwordEncoder.encode("123456"));
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/set-role")
    @Transactional
    @PreAuthorize("@perm.has(authentication,'au/user','update')")
    public ApiResponse<Object> setRole(@PathVariable String id, @RequestParam @NotBlank String roleId) {
        var user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        user.setRole(roleRepository.findById(roleId).orElseThrow(() -> new IllegalArgumentException("角色不存在")));
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/update-info")
    @Transactional
    @PreAuthorize("@perm.has(authentication,'au/user','update')")
    public ApiResponse<Object> updateInfo(@PathVariable String id, @RequestBody Map<String, Object> body) {
        var user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        var name = (String) body.get("name");
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        user.setName(name);

        var idCard = (String) body.get("idCard");
        if (idCard == null || idCard.isBlank()) {
            throw new IllegalArgumentException("身份证号不能为空");
        }
        var existByIdCard = userRepository.findByIdCard(idCard).orElse(null);
        if (existByIdCard != null && !existByIdCard.getId().equals(user.getId())) {
            throw new IllegalArgumentException("身份证号已注册");
        }
        user.setIdCard(idCard);
        var parsed = IdCardUtil.parse18(idCard);
        if (parsed.birthday() != null) {
            user.setBirthday(parsed.birthday());
        }
        if (parsed.gender() != null) {
            user.setGender(parsed.gender());
        }

        var phone = (String) body.get("phone");
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("手机号不能为空");
        }
        var existPhone = userRepository.findByPhone(phone).orElse(null);
        if (existPhone != null && !existPhone.getId().equals(user.getId())) {
            throw new IllegalArgumentException("手机号已注册");
        }
        user.setPhone(phone);

        var username = (String) body.get("username");
        if (username != null && !username.isBlank()) {
            var existUsername = userRepository.findByUsername(username).orElse(null);
            if (existUsername != null && !existUsername.getId().equals(user.getId())) {
                throw new IllegalArgumentException("账号已存在");
            }
            user.setUsername(username);
        }

        var statusStr = (String) body.get("status");
        if (statusStr != null && !statusStr.isBlank()) {
            try {
                user.setStatus(UserStatus.valueOf(statusStr));
            } catch (Exception ignored) {
            }
        }

        var postOptionId = (String) body.get("postOptionId");
        if (postOptionId != null && !postOptionId.isBlank()) {
            user.setPostOption(optionRepository.findById(postOptionId).orElse(null));
        } else {
            user.setPostOption(null);
        }

        var areaOptionId = (String) body.get("areaOptionId");
        if (areaOptionId != null && !areaOptionId.isBlank()) {
            user.setAreaOption(optionRepository.findById(areaOptionId).orElse(null));
        } else {
            user.setAreaOption(null);
        }

        return ApiResponse.ok();
    }
}
