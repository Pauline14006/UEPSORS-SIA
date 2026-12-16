package com.uep.sors.dto;

import com.uep.sors.entity.OrganizationOfficer;

import java.io.Serializable;
import java.time.LocalDateTime;

/** One officer as shown in the organization directory. */
public record OfficerDTO(Long userId, String fullName, String position, java.time.LocalDate dateElected)
        implements Serializable {

    public static OfficerDTO from(OrganizationOfficer o) {
        return new OfficerDTO(o.getUser().getId(), o.getUser().getFullName(), o.getPosition(), o.getDateElected());
    }
}
