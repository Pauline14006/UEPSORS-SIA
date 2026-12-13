package com.uep.sors.messaging;

import com.uep.sors.entity.User;
import com.uep.sors.repository.UserRepository;
import com.uep.sors.service.EmailTemplates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Subscriber 1 of application.status.changed: turns the event into an email message. */
@Component
@RequiredArgsConstructor
public class StatusEmailNotifier {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Optional<EmailMessage> toEmail(ApplicationStatusEvent event) {
        ApplicationStatusEvent.Data d = event.data();
        Optional<User> student = userRepository.findById(d.userId());
        return student.map(u -> EmailTemplates.applicationStatus(u.getEmail(), u.getFullName(),
                d.organizationName(), d.newStatus(), d.reviewNotes()));
    }
}
