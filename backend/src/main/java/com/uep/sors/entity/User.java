package com.uep.sors.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** Identity and Access: an account. Passwords are stored only as bcrypt hashes. */
@Getter
@Setter
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true, length = 20)
    private String studentId;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false)
    private String program;

    @Column(nullable = false)
    private Integer yearLevel;

    @Column(nullable = false, unique = true)
    private String email;

    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private Boolean isVerified = false;

    /**
     * Seeded demo account whose @uep.edu.ph inbox does not exist: it signs in without a one-time code.
     * Accounts made through sign-up or by the admin never have this set.
     */
    @JsonIgnore
    @Column(name = "is_demo_account", nullable = false)
    @org.hibernate.annotations.ColumnDefault("false")
    private Boolean demoAccount = false;

    /** Organization a PIO or Editor-in-Chief runs; null for students. */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    public Long getOrganizationId() {
        return organization == null ? null : organization.getId();
    }
}
