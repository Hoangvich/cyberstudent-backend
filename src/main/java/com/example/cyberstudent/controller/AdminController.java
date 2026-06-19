package com.example.cyberstudent.controller;

import com.example.cyberstudent.entity.Permission;
import com.example.cyberstudent.entity.Role;
import com.example.cyberstudent.entity.UserAccount;
import com.example.cyberstudent.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

class RoleUpdatePermissionsRequest {
    public List<Long> permissionIds;
}

class UserRoleUpdateRequest {
    public Long roleId;
}

class RoleCreateRequest {
    public String tenRole;
    public String moTa;
}

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')") // Phải có quyền ADMIN
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public List<UserAccount> getAllUsers(
            @org.springframework.web.bind.annotation.RequestParam(required = false) String keyword) {
        return adminService.getAllUsers(keyword);
    }

    @PutMapping("/users/{userId}/role")
    public UserAccount changeUserRole(@PathVariable Long userId, @RequestBody UserRoleUpdateRequest payload) {
        return adminService.changeUserRole(userId, payload.roleId);
    }

    @GetMapping("/roles")
    public List<Role> getAllRoles() {
        return adminService.getAllRoles();
    }

    @PostMapping("/roles")
    public Role createRole(@RequestBody RoleCreateRequest payload) {
        return adminService.createRole(payload.tenRole, payload.moTa);
    }

    @PutMapping("/roles/{roleId}/permissions")
    public Role updateRolePermissions(@PathVariable Long roleId, @RequestBody RoleUpdatePermissionsRequest payload) {
        return adminService.updateRolePermissions(roleId, payload.permissionIds);
    }

    @DeleteMapping("/roles/{roleId}")
    @org.springframework.web.bind.annotation.ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void deleteRole(@PathVariable Long roleId) {
        adminService.deleteRole(roleId);
    }

    @GetMapping("/permissions")
    public List<Permission> getAllPermissions() {
        return adminService.getAllPermissions();
    }
}
