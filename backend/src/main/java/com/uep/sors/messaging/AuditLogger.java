package com.uep.sors.messaging;

import com.uep.sors.entity.AuditLog;
import com.uep.sors.entity.User;
import com.uep.sors.logging.DataMasker;
import com.uep.sors.repository.AuditLogRepository;
import com.uep.sors.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Subscriber 2 of application.status.changed: records every decision in audit_logs. */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuditLogger {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    @Transactional
    public void record(ApplicationStatusEvent event) {
        ApplicationStatusEvent.Data d = event.data();
        AuditLog entry = new AuditLog();
        entry.setEventType("APPLICATION_" + d.newStatus());
        entry.setEntityType("APPLICATION");
        entry.setEntityId(d.applicationId());
        if (d.reviewedBy() != null) {
            userRepository.findById(d.reviewedBy()).ifPresent(entry::setActor);
        }
        String details = "Application #" + d.applicationId() + " to " + d.organizationName()
                + " set to " + d.newStatus()
                + (d.reviewNotes() == null || d.reviewNotes().isBlank() ? "" : ". Notes: " + d.reviewNotes());
        entry.setDetails(DataMasker.mask(details.length() > 1000 ? details.substring(0, 1000) : details));
        auditLogRepository.save(entry);
        log.info("Audit log written for application {} ({})", d.applicationId(), d.newStatus());
    }

    /** A user changed their own account (profile details or password). */
    @Transactional
    public void recordAccountChange(User actor, String eventType, String details) {
        AuditLog entry = new AuditLog();
        entry.setEventType(eventType);
        entry.setEntityType("USER");
        entry.setEntityId(actor.getId());
        entry.setActor(actor);
        entry.setDetails(DataMasker.mask(details.length() > 1000 ? details.substring(0, 1000) : details));
        auditLogRepository.save(entry);
    }
}
