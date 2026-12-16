package com.uep.sors.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Check;

import java.time.LocalDateTime;

/** The window during which an organization accepts applications. */
@Getter
@Setter
@Entity
@Table(name = "registration_periods")
@Check(name = "chk_periods_dates", constraints = "end_date > start_date")
public class RegistrationPeriod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "organization_id", nullable = false, foreignKey = @ForeignKey(name = "fk_periods_organization"))
    private Organization organization;

    @Column(nullable = false)
    private LocalDateTime startDate;

    @Column(nullable = false)
    private LocalDateTime endDate;

    @Column(nullable = false)
    private Boolean isActive = true;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @JsonProperty("organizationId")
    public Long getOrganizationId() { return organization == null ? null : organization.getId(); }

    @JsonProperty("open")
    public boolean isOpen() {
        LocalDateTime now = LocalDateTime.now();
        return Boolean.TRUE.equals(isActive) && !now.isBefore(startDate) && !now.isAfter(endDate);
    }
}
