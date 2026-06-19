package com.example.cyberstudent.repository;

import com.example.cyberstudent.entity.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByMaGv(String maGv);

    // Tìm kiếm theo username, mã GV, hoặc tên Role (không phân biệt hoa thường)
    @Query("""
        SELECT u FROM UserAccount u
        LEFT JOIN u.role r
        WHERE (:keyword IS NULL OR :keyword = ''
            OR LOWER(u.username)  LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(u.maGv)      LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(r.tenRole)   LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
        ORDER BY u.username ASC
    """)
    List<UserAccount> searchByKeyword(@Param("keyword") String keyword);
}
