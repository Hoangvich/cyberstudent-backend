package com.example.cyberstudent.config;

import com.example.cyberstudent.entity.Permission;
import com.example.cyberstudent.entity.Role;
import com.example.cyberstudent.entity.UserAccount;
import com.example.cyberstudent.repository.PermissionRepository;
import com.example.cyberstudent.repository.RoleRepository;
import com.example.cyberstudent.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AdminDataInitializer implements ApplicationRunner {

    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    public void run(ApplicationArguments args) {
        seedRolesAndPermissions();

        Role adminRole = roleRepository.findByTenRole("ADMIN").orElseThrow();
        Role gvRole = roleRepository.findByTenRole("GIAO_VIEN").orElseThrow();

        List<UserAccount> allUsers = userAccountRepository.findAll();
        for (UserAccount user : allUsers) {
            if (user.getRole() == null) {
                user.setRole(gvRole);
                userAccountRepository.save(user);
            }
        }

        if (userAccountRepository.existsByUsername(adminUsername)) {
            UserAccount existingAdmin = userAccountRepository.findByUsername(adminUsername).orElseThrow();
            existingAdmin.setRole(adminRole);
            userAccountRepository.save(existingAdmin);
            return;
        }

        UserAccount admin = new UserAccount();
        admin.setUsername(adminUsername);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole(adminRole);
        userAccountRepository.save(admin);
    }

    private void seedRolesAndPermissions() {
        Permission pReadHs = getOrCreatePermission("READ_HOCSINH", "Xem hoc sinh");
        Permission pWriteHs = getOrCreatePermission("WRITE_HOCSINH", "Sua hoc sinh");
        Permission pReadLh = getOrCreatePermission("READ_LOPHOC", "Xem lop hoc");
        Permission pWriteLh = getOrCreatePermission("WRITE_LOPHOC", "Sua lop hoc");
        Permission pReadGv = getOrCreatePermission("READ_GIAOVIEN", "Xem giao vien");
        Permission pWriteGv = getOrCreatePermission("WRITE_GIAOVIEN", "Sua giao vien");

        getOrCreateRole(
                "ADMIN",
                "Quan tri vien toan quyen",
                List.of(pReadHs, pWriteHs, pReadLh, pWriteLh, pReadGv, pWriteGv)
        );
        getOrCreateRole(
                "GIAO_VIEN",
                "Giao vien",
                List.of(pReadHs, pWriteHs, pReadLh, pReadGv)
        );
        getOrCreateRole(
                "BAN_GIAM_HIEU",
                "Ban giam hieu",
                List.of(pReadHs, pReadLh, pReadGv)
        );
    }

    private Permission getOrCreatePermission(String maQuyen, String moTa) {
        Permission existing = permissionRepository.findByMaQuyen(maQuyen);
        if (existing != null) {
            return existing;
        }
        return permissionRepository.save(new Permission(maQuyen, moTa));
    }

    private Role getOrCreateRole(String tenRole, String moTa, List<Permission> permissions) {
        Role role = roleRepository.findByTenRole(tenRole).orElseGet(() -> new Role(tenRole, moTa));
        role.setMoTa(moTa);
        role.getPermissions().addAll(permissions);
        return roleRepository.save(role);
    }
}
