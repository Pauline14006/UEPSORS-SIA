package com.uep.sors.dto;

import com.uep.sors.entity.Event;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Read model for events. "organizer" is the organization's name, joined through organization_id. */
public record EventDTO(Long id, String title, String description, String location, LocalDateTime eventDate,
                       Long organizationId, String organizer, LocalDateTime createdAt) implements Serializable {

    public static EventDTO from(Event e) {
        return new EventDTO(e.getId(), e.getTitle(), e.getDescription(), e.getLocation(), e.getEventDate(),
                e.getOrganization() == null ? null : e.getOrganization().getId(),
                e.getOrganization() == null ? "UEP" : e.getOrganization().getName(),
                e.getCreatedAt());
    }
}
