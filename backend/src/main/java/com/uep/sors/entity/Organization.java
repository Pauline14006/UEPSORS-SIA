package com.uep.sors.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Organization and Content Directory: a student organization.
 * Parent table of organization_officers, registration_periods, applications, events and articles.
 */
@Entity
@Table(name = "organizations")
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String category;

    @Column(length = 500)
    private String logoUrl;

    @OneToMany(mappedBy = "organization", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id ASC")
    private List<OrganizationOfficer> officers = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }
    public List<OrganizationOfficer> getOfficers() { return officers; }

    /** Replaces the officer list, keeping the bidirectional link consistent. */
    public void setOfficerNames(List<String> names) {
        officers.clear();
        if (names == null) return;
        for (String n : names) {
            if (n != null && !n.isBlank()) {
                officers.add(new OrganizationOfficer(this, n.trim()));
            }
        }
    }

    public List<String> getOfficerNames() {
        return officers.stream().map(OrganizationOfficer::getOfficerName).toList();
    }
}
