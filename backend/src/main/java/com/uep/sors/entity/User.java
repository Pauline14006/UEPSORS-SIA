package com.uep.sors.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

/**
 * Identity and Access: an account. Passwords are stored only as bcrypt hashes.
 * Every account except the administrator belongs to a student, so the database requires the
 * student details (ID, birth date, program, year level) on all other accounts.
 * Age is not stored: it changes every year, so it is worked out from birth_date.
 */
@Getter
@Setter
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(name = "uk_users_student_id", columnNames = "student_id"),
        @UniqueConstraint(name = "uk_users_email", columnNames = "email")})
@Check(name = "chk_users_student_details",
        constraints = "role = 'ADMIN' OR (student_id IS NOT NULL AND birth_date IS NOT NULL AND program IS NOT NULL AND year_level IS NOT NULL)")
@Check(name = "chk_users_year_level", constraints = "year_level BETWEEN 1 AND 6")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(length = 20)
    private String studentId;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(length = 150)
    private String program;

    private Integer yearLevel;

    @Column(nullable = false)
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
    @JoinColumn(name = "organization_id", foreignKey = @ForeignKey(name = "fk_users_organization"))
    private Organization organization;

    @JsonIgnore
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @JsonIgnore
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /** Age in whole years, worked out from the birth date; null for the administrator. */
    public Integer getAge() {
        return birthDate == null ? null : Period.between(birthDate, LocalDate.now()).getYears();
    }

    public Long getOrganizationId() {
        return organization == null ? null : organization.getId();
    }
}
