package com.uep.sors.service;

import com.uep.sors.dto.ApplicationSubmissionDTO;
import com.uep.sors.entity.*;
import com.uep.sors.exception.DuplicateApplicationException;
import com.uep.sors.exception.NotFoundException;
import com.uep.sors.exception.RegistrationClosedException;
import com.uep.sors.messaging.ApplicationStatusEvent;
import com.uep.sors.messaging.EventPublisher;
import com.uep.sors.repository.ApplicationRepository;
import com.uep.sors.repository.OrganizationRepository;
import com.uep.sors.repository.RegistrationPeriodRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Membership Application and Review subsystem. */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final OrganizationRepository organizationRepository;
    private final RegistrationPeriodRepository registrationPeriodRepository;
    private final EventPublisher eventPublisher;

    /**
     * Submit an application. Three checks, in order:
     * organization exists, registration window is open, no active application already.
     */
    @Transactional
    public Application submitApplication(ApplicationSubmissionDTO dto, User student) {
        Organization org = organizationRepository.findById(dto.getOrganizationId())
                .orElseThrow(() -> new NotFoundException("Organization not found"));
        log.info("Application from student {} to organization {}", student.getStudentId(), org.getId());

        RegistrationPeriod period = registrationPeriodRepository
                .findFirstByOrganization_IdOrderByEndDateDesc(org.getId())
                .orElseThrow(() -> new RegistrationClosedException(
                        "Registration is not open for " + org.getName() + "."));
        if (!period.isOpen()) {
            log.warn("Registration closed for organization {}", org.getId());
            throw new RegistrationClosedException("Registration is currently closed. Registration period: "
                    + period.getStartDate() + " to " + period.getEndDate());
        }

        Optional<Application> existing = applicationRepository.findByUser_IdAndOrganization_Id(student.getId(), org.getId());
        Application application;
        if (existing.isPresent()) {
            application = existing.get();
            if (application.getStatus() == ApplicationStatus.PENDING
                    || application.getStatus() == ApplicationStatus.APPROVED) {
                log.warn("Duplicate application from student {} to organization {}", student.getStudentId(), org.getId());
                throw new DuplicateApplicationException("You already have an active application for this organization.");
            }
            // Re-applying after a rejection or withdrawal reuses the row (one row per student and org).
            application.setStatus(ApplicationStatus.PENDING);
            application.setSubmittedAt(LocalDateTime.now());
            application.setReviewedAt(null);
            application.setReviewedBy(null);
            application.setReviewNotes(null);
        } else {
            application = new Application();
            application.setUser(student);
            application.setOrganization(org);
        }
        application.setContactNumber(dto.getContactNumber());
        application.setReasonForJoining(dto.getReasonForJoining());
        application.setSkills(dto.getSkills());
        application.setPreviousExperience(dto.getPreviousExperience());
        application.setFacebookLink(dto.getFacebookLink());

        Application saved = applicationRepository.save(application);
        log.info("Application {} saved as PENDING", saved.getId());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Application> getApplicationsByOrganization(Long organizationId, User viewer) {
        checkPioScope(organizationId, viewer);
        return applicationRepository.findByOrganization_IdOrderBySubmittedAtDesc(organizationId);
    }

    @Transactional(readOnly = true)
    public Application getApplicationById(Long id, User viewer) {
        Application a = find(id);
        if (viewer.getRole() == Role.STUDENT && !a.getUser().getId().equals(viewer.getId())) {
            throw new AccessDeniedException("Students can only view their own applications.");
        }
        checkPioScope(a.getOrganization().getId(), viewer);
        return a;
    }

    @Transactional(readOnly = true)
    public List<Application> getMyApplications(User student) {
        return applicationRepository.findByUser_IdOrderBySubmittedAtDesc(student.getId());
    }

    @Transactional(readOnly = true)
    public List<Application> getApplicationsByStudentNumber(String studentNumber, User viewer) {
        if (viewer.getRole() == Role.STUDENT && !viewer.getStudentId().equals(studentNumber)) {
            throw new AccessDeniedException("Students can only view their own applications.");
        }
        return applicationRepository.findByUser_StudentIdOrderBySubmittedAtDesc(studentNumber);
    }

    @Transactional
    public void deleteApplication(Long id) {
        applicationRepository.delete(find(id));
        log.info("Application {} deleted", id);
    }

    @Transactional
    public Application approveApplication(Long id, String reviewNotes, User reviewer) {
        return decide(id, ApplicationStatus.APPROVED, reviewNotes, reviewer);
    }

    /** Rejected applications are kept (not deleted) for the data retention policy. */
    @Transactional
    public Application rejectApplication(Long id, String reviewNotes, User reviewer) {
        return decide(id, ApplicationStatus.REJECTED, reviewNotes, reviewer);
    }

    private Application decide(Long id, ApplicationStatus status, String notes, User reviewer) {
        Application a = find(id);
        checkPioScope(a.getOrganization().getId(), reviewer);
        if (a.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalArgumentException("Only pending applications can be " + status.name().toLowerCase() + ".");
        }
        a.setStatus(status);
        a.setReviewedAt(LocalDateTime.now());
        a.setReviewedBy(reviewer);
        a.setReviewNotes(notes);
        Application saved = applicationRepository.save(a);
        log.info("Application {} set to {}", id, status);

        // Publish-Subscribe: email notifier + audit logger react to this one event.
        eventPublisher.publishStatusChanged(ApplicationStatusEvent.of(new ApplicationStatusEvent.Data(
                saved.getId(), saved.getOrganization().getId(), saved.getOrganization().getName(),
                saved.getUser().getId(), status.name(), reviewer.getId(), notes)));
        return saved;
    }

    private Application find(Long id) {
        return applicationRepository.findById(id).orElseThrow(() -> new NotFoundException("Application not found"));
    }

    /** RBAC scope: an officer (PIO or Editor-in-Chief) only sees and decides on applications to their own organization. */
    private static void checkPioScope(Long organizationId, User user) {
        if (user.getRole().isOrganizationOfficer() && !organizationId.equals(user.getOrganizationId())) {
            throw new AccessDeniedException("Officers can only manage applications to their own organization.");
        }
    }
}
