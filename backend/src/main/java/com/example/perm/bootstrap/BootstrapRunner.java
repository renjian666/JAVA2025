package com.example.perm.bootstrap;

import com.example.perm.common.UserStatus;
import com.example.perm.entity.ModuleEntity;
import com.example.perm.entity.OptionEntity;
import com.example.perm.entity.RoleEntity;
import com.example.perm.entity.RoleModulePermEntity;
import com.example.perm.entity.UserEntity;
import com.example.perm.repo.ModuleRepository;
import com.example.perm.repo.OptionRepository;
import com.example.perm.repo.RoleModulePermRepository;
import com.example.perm.repo.RoleRepository;
import com.example.perm.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class BootstrapRunner implements CommandLineRunner {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final OptionRepository optionRepository;
    private final ModuleRepository moduleRepository;
    private final RoleModulePermRepository roleModulePermRepository;
    private final PasswordEncoder passwordEncoder;

    public BootstrapRunner(RoleRepository roleRepository,
                           UserRepository userRepository,
                           OptionRepository optionRepository,
                           ModuleRepository moduleRepository,
                           RoleModulePermRepository roleModulePermRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.optionRepository = optionRepository;
        this.moduleRepository = moduleRepository;
        this.roleModulePermRepository = roleModulePermRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        var adminRole = roleRepository.findByRoleName("ADMIN").orElseGet(() -> {
            var r = new RoleEntity();
            r.setRoleName("ADMIN");
            r.setRoleDesc("系统管理员");
            return roleRepository.save(r);
        });
        var userRole = roleRepository.findByRoleName("USER").orElseGet(() -> {
            var r = new RoleEntity();
            r.setRoleName("USER");
            r.setRoleDesc("普通用户");
            return roleRepository.save(r);
        });

        ensureOption("POST", "管理员", "ADMIN", 1);
        ensureOption("POST", "员工", "STAFF", 2);
        ensureOption("AREA", "一区", "A1", 1);
        ensureOption("AREA", "二区", "A2", 2);

        var root = ensureModule(null, "系统管理", "sys", 1, 1, "anticon-menu", "系统", "sys", "/admin");
        var mUser = ensureModule(root, "账号管理", "userMng", 2, 1001, "anticon-user", "系统", "au/user", "/admin/users");
        var mRole = ensureModule(root, "角色管理", "roleMng", 2, 1002, "anticon-team", "系统", "au/role", "/admin/roles");
        var mOpt = ensureModule(root, "选项管理", "optionMng", 2, 1003, "anticon-setting", "系统", "au/option", "/admin/options");
        var mMod = ensureModule(root, "模块管理", "moduleMng", 2, 1004, "anticon-appstore", "系统", "au/module", "/admin/modules");
        var mPerm = ensureModule(root, "权限配置", "permMng", 2, 1005, "anticon-safety", "系统", "au/perm", "/admin/perms");

        var crmRoot = ensureModule(null, "营销管理", "crm", 1, 2, "anticon-branches", "营销", "crm", null);
        var mCustomer = ensureModule(crmRoot, "客户管理", "customerMng", 2, 2001, "anticon-idcard", "营销", "crm/customer", "/admin/customers");
        var mArea = ensureModule(crmRoot, "片区管理", "areaMng", 2, 2002, "anticon-environment", "营销", "crm/area", "/admin/areas");
        var mStaff = ensureModule(crmRoot, "营销人员", "staffMng", 2, 2003, "anticon-usergroup-add", "营销", "crm/staff", "/admin/staffs");
        var mProduct = ensureModule(crmRoot, "产品管理", "productMng", 2, 2004, "anticon-shopping", "营销", "crm/product", null);
        var mDevice = ensureModule(mProduct, "单体设备", "deviceMng", 3, 2101, "anticon-tool", "营销", "crm/device", "/admin/devices");
        var mSpare = ensureModule(mProduct, "备品备件", "spareMng", 3, 2102, "anticon-database", "营销", "crm/spare", "/admin/spare-parts");
        var mPackage = ensureModule(mProduct, "设备成套", "packageMng", 3, 2103, "anticon-inbox", "营销", "crm/package", "/admin/packages");
        var mPrice = ensureModule(crmRoot, "价格本管理", "priceMng", 2, 2005, "anticon-dollar", "营销", "crm/price", "/admin/price-book");

        // 信息管理放在应收账(4) 与 日常(6) 之间
        var infoRoot = ensureModule(null, "信息管理", "infoMng", 1, 5, "anticon-notification", "信息", "info", null);
        var mCompanyInfo = ensureModule(infoRoot, "公司信息发布", "companyInfo", 2, 5001, "anticon-notification", "信息", "crm/company-info", "/admin/company-info");

        var mDailyRoot = ensureModule(null, "日常管理", "dailyMng", 1, 6, "anticon-calendar", "日常", "daily", null);
        var mDirection = ensureModule(mDailyRoot, "去向管理", "directionMng", 2, 5001, "anticon-environment", "日常", "daily/direction", "/admin/directions");
        var mWeekly = ensureModule(mDailyRoot, "周报管理", "weeklyReport", 2, 5002, "anticon-profile", "日常", "daily/weekly-report", "/admin/weekly-reports");
        // 月报功能未启用，确保清理残留模块/权限
        removeModule("daily/monthly-report");
        var mContractRoot = ensureModule(null, "合同管理", "contractMng", 1, 3, "anticon-file-text", "合同", "crm/contract", null);
        var mContractBasic = ensureModule(mContractRoot, "合同基本信息管理", "contractBasic", 2, 3001, "anticon-profile", "合同", "crm/contract-basic", "/admin/contracts");
        var mContractExec = ensureModule(mContractRoot, "合同执行动态", "contractExec", 2, 3002, "anticon-linechart", "合同", "crm/contract-exec", "/admin/contract-executions");
        var mContractNotice = ensureModule(mContractRoot, "审批通知", "contractNotice", 2, 3003, "anticon-bell", "合同", "crm/contract-approval-notice", "/admin/contract-approval-notices");
        var mReceivableRoot = ensureModule(null, "应收账管理", "receivableMng", 1, 4, "anticon-reconciliation", "合同", "crm/receivable", null);
        var mReceivablePlan = ensureModule(mReceivableRoot, "应收账计划", "receivablePlan", 2, 4001, "anticon-schedule", "合同", "crm/receivable-plan", "/admin/receivable-plans");
        var mReceivableEntry = ensureModule(mReceivableRoot, "应收账录入", "receivableEntry", 2, 4002, "anticon-edit", "合同", "crm/receivable-entry", "/admin/receivable-entries");
        var mReceivableReminder = ensureModule(mReceivableRoot, "应收账提醒", "receivableReminder", 2, 4003, "anticon-bell", "合同", "crm/receivable-reminder", "/admin/receivable-reminders");
        var mReceivableQuery = ensureModule(mReceivableRoot, "应收账查询", "receivableQuery", 2, 4004, "anticon-search", "合同", "crm/receivable-query", "/admin/receivables");

        var admin = userRepository.findByUsername("admin").orElseGet(() -> {
            var u = new UserEntity();
            u.setName("系统管理员");
            u.setIdCard("110101199001010011");
            u.setPhone("13800000000");
            u.setUsername("admin");
            u.setPassword(passwordEncoder.encode("123456"));
            u.setRole(adminRole);
            u.setStatus(UserStatus.ACTIVE);
            return userRepository.save(u);
        });
        if (admin.getRole() == null || !"ADMIN".equalsIgnoreCase(admin.getRole().getRoleName())) {
            admin.setRole(adminRole);
            admin.setStatus(UserStatus.ACTIVE);
            admin.setPassword(passwordEncoder.encode("123456"));
            userRepository.save(admin);
        }

        var allModules = List.of(
                mUser, mRole, mOpt, mMod, mPerm,
                crmRoot, mCustomer, mArea, mStaff, mProduct, mDevice, mSpare, mPackage, mPrice,
                infoRoot, mCompanyInfo,
                mDailyRoot, mDirection, mWeekly,
                mContractRoot, mContractBasic, mContractExec, mContractNotice,
                mReceivableRoot, mReceivablePlan, mReceivableEntry, mReceivableReminder, mReceivableQuery);
        for (var mod : allModules) {
            ensureRolePerm(adminRole, mod, true, true, true, true);
        }
        ensureRolePerm(userRole, mCompanyInfo, true, false, false, true);
        ensureRolePerm(userRole, mDirection, true, true, true, true);
        ensureRolePerm(userRole, mWeekly, true, true, true, true);
        for (var mod : allModules) {
            ensureRolePerm(userRole, mod, false, false, false, false);
        }
    }

    private void removeModule(String permKey) {
        var moduleOpt = moduleRepository.findByPermKey(permKey);
        if (moduleOpt.isEmpty()) return;
        var module = moduleOpt.get();
        var perms = roleModulePermRepository.findByModule_PermKey(permKey);
        roleModulePermRepository.deleteAll(perms);
        moduleRepository.delete(module);
    }

    private void ensureOption(String groupKey, String title, String value, int orderNo) {
        var existing = optionRepository.findByGroupKeyOrderByOrderNoAsc(groupKey).stream()
                .filter(o -> value.equals(o.getValue()))
                .findFirst();
        if (existing.isPresent()) {
            return;
        }
        var o = new OptionEntity();
        o.setGroupKey(groupKey);
        o.setTitle(title);
        o.setValue(value);
        o.setOrderNo(orderNo);
        optionRepository.save(o);
    }

    private ModuleEntity ensureModule(ModuleEntity parent, String cnName, String enName, int level, int orderNo, String icon, String groupName, String permKey, String path) {
        var existing = moduleRepository.findByPermKey(permKey).orElse(null);
        if (existing != null) {
            existing.setCnName(cnName);
            existing.setEnName(enName);
            existing.setLevel(level);
            existing.setOrderNo(orderNo);
            existing.setIcon(icon);
            existing.setGroupName(groupName);
            existing.setPath(path);
            existing.setParent(parent);
            existing.setIsParent(true);
            existing.setExpanded(true);
            return moduleRepository.save(existing);
        }
        var m = new ModuleEntity();
        m.setCnName(cnName);
        m.setEnName(enName);
        m.setLevel(level);
        m.setOrderNo(orderNo);
        m.setIcon(icon);
        m.setGroupName(groupName);
        m.setPermKey(permKey);
        m.setPath(path);
        m.setParent(parent);
        m.setIsParent(true);
        m.setExpanded(true);
        return moduleRepository.save(m);
    }

    private void ensureRolePerm(RoleEntity role, ModuleEntity module, boolean canRead, boolean canAdd, boolean canUpdate, boolean canSee) {
        var existing = roleModulePermRepository.findByRole_IdAndModule_Id(role.getId(), module.getId());
        if (existing.isPresent()) {
            return;
        }
        var p = new RoleModulePermEntity();
        p.setRole(role);
        p.setModule(module);
        p.setCanRead(canRead);
        p.setCanAdd(canAdd);
        p.setCanUpdate(canUpdate);
        p.setCanSee(canSee);
        roleModulePermRepository.save(p);
    }
}
