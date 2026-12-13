package com.uep.sors.messaging;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/** Event published to the application.status.changed exchange when a PIO decides on an application. */
public record ApplicationStatusEvent(String eventType, String eventId, LocalDateTime timestamp, String source,
                                     Data data) implements Serializable {

    public record Data(Long applicationId, Long organizationId, String organizationName, Long userId,
                       String newStatus, Long reviewedBy, String reviewNotes) implements Serializable { }

    public static ApplicationStatusEvent of(Data data) {
        return new ApplicationStatusEvent("application.status.changed", UUID.randomUUID().toString(),
                LocalDateTime.now(), "membership-application-service", data);
    }
}
