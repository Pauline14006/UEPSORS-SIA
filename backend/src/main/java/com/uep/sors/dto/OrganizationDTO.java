package com.uep.sors.dto;

import com.uep.sors.entity.Organization;

import java.io.Serializable;
import java.util.List;

/**
 * Read model for organizations. Serializable so it can be stored in the Redis cache.
 * {@code officers} keeps the display text ("President: Ana Reyes") used by the existing pages;
 * {@code officerDetails} has the structured rows (user, position, date elected).
 */
public record OrganizationDTO(Long id, String name, String description, String category,
                              String logoUrl, List<String> officers, List<OfficerDTO> officerDetails)
        implements Serializable {

    public static OrganizationDTO from(Organization o) {
        return new OrganizationDTO(o.getId(), o.getName(), o.getDescription(), o.getCategory(),
                o.getLogoUrl(), List.copyOf(o.getOfficerNames()),
                o.getOfficers().stream().map(OfficerDTO::from).toList());
    }
}
