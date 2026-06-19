package com.example.cyberstudent.service;

import com.example.cyberstudent.dto.request.LoginRequest;
import com.example.cyberstudent.dto.request.RegisterRequest;
import com.example.cyberstudent.dto.response.AuthResponse;
import com.example.cyberstudent.entity.GiaoVien;
import com.example.cyberstudent.entity.Role;
import com.example.cyberstudent.entity.UserAccount;
import com.example.cyberstudent.exception.ResourceNotFoundException;
import com.example.cyberstudent.repository.GiaoVienRepository;
import com.example.cyberstudent.repository.UserAccountRepository;
import com.example.cyberstudent.repository.RoleRepository;
import com.example.cyberstudent.security.JwtService;
import com.example.cyberstudent.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final GiaoVienRepository giaoVienRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;


    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userAccountRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại");
        }

        String maGv = request.getMaGv().trim();
        GiaoVien giaoVien = giaoVienRepository.findById(maGv)
                .orElseThrow(() -> new ResourceNotFoundException("Mã giáo viên không tồn tại trong hệ thống"));

        if (userAccountRepository.existsByMaGv(maGv)) {
            throw new IllegalArgumentException("Giáo viên này đã có tài khoản đăng ký");
        }

        UserAccount account = new UserAccount();
        account.setUsername(request.getUsername().trim());
        account.setPassword(passwordEncoder.encode(request.getPassword())); // Mã hóa BCrypt
        Role roleGV = roleRepository.findByTenRole("GIAO_VIEN")
                .orElseThrow(() -> new RuntimeException("Chưa cấu hình Role GIAO_VIEN"));
        account.setRole(roleGV);
        account.setMaGv(maGv);
        userAccountRepository.save(account);

        java.util.List<String> perms = account.getRole() != null ? account.getRole().getPermissions().stream().map(p -> p.getMaQuyen()).collect(java.util.stream.Collectors.toList()) : java.util.Collections.emptyList();
        String token = jwtService.generateToken(new UserPrincipal(account));
        return new AuthResponse(token, account.getUsername(), account.getRole() != null ? account.getRole().getTenRole() : "", maGv, giaoVien.getTenGv(), perms);
    }


    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername().trim(),
                        request.getPassword())
        );

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String token = jwtService.generateToken(principal);

        String tenGv = (principal.getMaGv() != null)
                ? giaoVienRepository.findById(principal.getMaGv()).map(GiaoVien::getTenGv).orElse(null)
                : null;

        java.util.List<String> perms = principal.getAuthorities().stream().map(a -> a.getAuthority()).collect(java.util.stream.Collectors.toList());
        return new AuthResponse(token, principal.getUsername(), principal.getRole() != null ? principal.getRole().getTenRole() : "", principal.getMaGv(), tenGv, perms);
    }

    public AuthResponse currentUser(UserPrincipal principal) {
        String tenGv = (principal.getMaGv() != null)
                ? giaoVienRepository.findById(principal.getMaGv()).map(GiaoVien::getTenGv).orElse(null)
                : null;
        // token = null vì client đã có rồi
        java.util.List<String> perms = principal.getAuthorities().stream().map(a -> a.getAuthority()).collect(java.util.stream.Collectors.toList());
        return new AuthResponse(null, principal.getUsername(), principal.getRole() != null ? principal.getRole().getTenRole() : "", principal.getMaGv(), tenGv, perms);
    }
}
