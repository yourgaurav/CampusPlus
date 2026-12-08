package com.gauav.CampusPlus.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name="users")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false , length = 100)
    private String name;
    @Column(nullable=false,unique = true ,length = 150)
    private String email;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false , length=30)
    private UserRole role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @Column(length = 255, nullable = true)
    private String password;

}
