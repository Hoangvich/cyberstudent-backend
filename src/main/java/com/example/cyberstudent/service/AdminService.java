package com.example.cyberstudent.service;

import com.example.cyberstudent.entity.Permission;
import com.example.cyberstudent.entity.Role;
import com.example.cyberstudent.entity.UserAccount;
import com.example.cyberstudent.exception.FieldValidationException;
import com.example.cyberstudent.exception.ResourceNotFoundException;
import com.example.cyberstudent.repository.PermissionRepository;
import com.example.cyberstudent.repository.RoleRepository;
import com.example.cyberstudent.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public List<UserAccount> getAllUsers(String keyword) {
        // Nếu keyword rỗng/null → trả toàn bộ, ngược lại → tìm kiếm từ DB
        if (keyword == null || keyword.isBlank()) {
            return userAccountRepository.findAll();
        }
        return userAccountRepository.searchByKeyword(keyword.trim());
    }

    @Transactional
    public UserAccount changeUserRole(Long userId, Long roleId) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò"));
        
        user.setRole(role);
        return userAccountRepository.save(user);
    }

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }

    @Transactional
    public Role createRole(String tenRole, String moTa) {
        // Chuẩn hóa tên role: bỏ dấu, viết hoa, khoảng trắng → gạch dưới
        String normalized = java.text.Normalizer
                .normalize(tenRole == null ? "" : tenRole.trim(), java.text.Normalizer.Form.NFD)
                .replaceAll("[\\p{InCombiningDiacriticalMarks}]", "")
                .replaceAll("[đĐ]", "d")
                .toUpperCase()
                .replaceAll("[\\s\\-]+", "_")
                .replaceAll("[^A-Z0-9_]", "")
                .replaceAll("^_+|_+$", "");

        if (normalized.isEmpty()) {
            throw new FieldValidationException("tenRole", "Tên Role không hợp lệ, vui lòng chỉ dùng chữ cái, số và gạch dưới");
        }

        if (roleRepository.findByTenRole(normalized).isPresent()) {
            throw new FieldValidationException("tenRole", "Vai trò \"" + normalized + "\" đã tồn tại trong hệ thống");
        }
        return roleRepository.save(new Role(normalized, moTa));
    }

    @Transactional
    public Role updateRolePermissions(Long roleId, List<Long> permissionIds) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò"));
        
        Set<Permission> permissions = permissionIds.stream()
                .map(id -> permissionRepository.findById(id).orElseThrow())
                .collect(Collectors.toSet());
        
        role.setPermissions(permissions);
        return roleRepository.save(role);
    }

    @Transactional
    public void deleteRole(Long roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vai trò"));

        // Không cho xóa các role hệ thống mặc định
        List<String> systemRoles = List.of("ADMIN", "GIAO_VIEN", "BAN_GIAM_HIEU");
        if (systemRoles.contains(role.getTenRole())) {
            throw new IllegalArgumentException("Không thể xóa vai trò hệ thống mặc định: " + role.getTenRole());
        }

        // Kiểm tra xem có user nào đang dùng role này không
        long count = userAccountRepository.findAll().stream()
                .filter(u -> u.getRole() != null && u.getRole().getId().equals(roleId))
                .count();
        if (count > 0) {
            throw new IllegalArgumentException("Không thể xóa vì còn " + count + " người dùng đang sử dụng vai trò này");
        }

        roleRepository.delete(role);
    }
}
