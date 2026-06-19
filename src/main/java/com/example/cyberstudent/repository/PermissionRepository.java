package com.example.cyberstudent.repository;

import com.example.cyberstudent.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Permission findByMaQuyen(String maQuyen);
}
