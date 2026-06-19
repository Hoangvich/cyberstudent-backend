package com.example.cyberstudent.repository;

import com.example.cyberstudent.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByTenRole(String tenRole);
}
