package com.uep.sors.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * An officer of an organization: links a user account to an organization with a position.
 * One row per officer (1NF). UNIQUE(user_id, organization_id): a user holds at most one
 * officer position in the same organization.
 */
@Entity
@Table(name = "organization_officers",
        uniqueConstraints = @UniqueConstraint(name = "uk_officer_user_org", columnNames = {"user_id", "organization_id"}))
public class OrganizationOfficer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false, length = 100)
    private String position;

    @Column(name = "date_elected", nullable = false)
    private LocalDateTime dateElected;

    protected OrganizationOfficer() { }

    public OrganizationOfficer(Organization organization, User user, String position, LocalDateTime dateElected) {
        this.organization = organization;
        this.user = user;
        this.position = position;
        this.dateElected = dateElected == null ? LocalDateTime.now() : dateElected;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Organization getOrganization() { return organization; }
    public String getPosition() { return position; }
    public LocalDateTime getDateElected() { return dateElected; }

    /** Display text, for example "President: Ana Reyes". */
    public String getDisplayName() {
        return position + ": " + user.getFullName();
    }
}
