package com.uep.sors.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Membership Application and Review: one student's application to one organization.
 *
 * 3NF: student details (name, email, program, year) are NOT stored here; they depend on the
 * student, so they live in users and are reached through user_id. The read-only JSON
 * properties below keep the API response shape the frontend already uses.
 */
@Getter
@Setter
@Entity
@Table(name = "applications",
        uniqueConstraints = @UniqueConstraint(name = "uk_application_user_org",
                columnNames = {"user_id", "organization_id"}))
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false, length = 20)
    private String contactNumber;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reasonForJoining;

    @Column(columnDefinition = "TEXT")
    private String skills;

    @Column(columnDefinition = "TEXT")
    private String previousExperience;

    @Column(length = 500)
    private String facebookLink;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status = ApplicationStatus.PENDING;

    @Column(nullable = false)
    private LocalDateTime submittedAt;

    private LocalDateTime reviewedAt;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @Column(length = 500)
    private String reviewNotes;

    @PrePersist
    protected void onCreate() {
        if (submittedAt == null) submittedAt = LocalDateTime.now();
    }

    // ─── Derived, read-only JSON fields (joined from users / organizations) ───
    @JsonProperty("organizationId")
    public Long getOrganizationId() { return organization == null ? null : organization.getId(); }

    @JsonProperty("organizationName")
    public String getOrganizationName() { return organization == null ? null : organization.getName(); }

    @JsonProperty("userId")
    public Long getUserId() { return user == null ? null : user.getId(); }

    @JsonProperty("studentNumber")
    public String getStudentNumber() { return user == null ? null : user.getStudentId(); }

    @JsonProperty("fullName")
    public String getFullName() { return user == null ? null : user.getFullName(); }

    @JsonProperty("email")
    public String getEmail() { return user == null ? null : user.getEmail(); }

    @JsonProperty("program")
    public String getProgram() { return user == null ? null : user.getProgram(); }

    @JsonProperty("yearLevel")
    public Integer getYearLevel() { return user == null ? null : user.getYearLevel(); }

    @JsonProperty("reviewedByName")
    public String getReviewedByName() { return reviewedBy == null ? null : reviewedBy.getFullName(); }
}
