package com.uep.sors.entity;

import jakarta.persistence.*;

/** One officer of an organization (1NF: one officer per row instead of a list in a column). */
@Entity
@Table(name = "organization_officers")
public class OrganizationOfficer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "officer_name", nullable = false)
    private String officerName;

    protected OrganizationOfficer() { }

    public OrganizationOfficer(Organization organization, String officerName) {
        this.organization = organization;
        this.officerName = officerName;
    }

    public Long getId() { return id; }
    public Organization getOrganization() { return organization; }
    public String getOfficerName() { return officerName; }
    public void setOfficerName(String officerName) { this.officerName = officerName; }
}
