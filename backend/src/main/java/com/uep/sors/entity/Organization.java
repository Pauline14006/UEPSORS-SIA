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

    /** Category of a student publication; its officer account is an Editor-in-Chief instead of a PIO. */
    public static final String PUBLICATION = "Publication";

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

    public boolean isPublication() { return PUBLICATION.equalsIgnoreCase(category); }

    /** The kind of officer account this organization gets: Editor-in-Chief for a publication, otherwise PIO. */
    public Role officerRole() { return isPublication() ? Role.EDITOR_IN_CHIEF : Role.PIO; }

    /** Adds an officer, keeping the bidirectional link consistent. */
    public void addOfficer(User user, String position, java.time.LocalDateTime dateElected) {
        officers.add(new OrganizationOfficer(this, user, position, dateElected));
    }

    public void clearOfficers() {
        officers.clear();
    }

    /** Display text for each officer, for example "President: Ana Reyes". */
    public List<String> getOfficerNames() {
        return officers.stream().map(OrganizationOfficer::getDisplayName).toList();
    }
}
