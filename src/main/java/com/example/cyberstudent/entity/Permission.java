package com.example.cyberstudent.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "permission")
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_quyen", unique = true, nullable = false, length = 50)
    private String maQuyen;

    @Column(name = "mo_ta", length = 255)
    private String moTa;

    public Permission(String maQuyen, String moTa) {
        this.maQuyen = maQuyen;
        this.moTa = moTa;
    }
}
