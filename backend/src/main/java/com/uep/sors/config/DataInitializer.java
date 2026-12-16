package com.uep.sors.config;

import com.uep.sors.entity.*;
import com.uep.sors.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Demo data, inserted once into an empty database.
 * Registration windows are relative to today, so the demo always has open, closed and upcoming windows:
 * organizations 1 to 10 are open, 11 (Kappa Nu Gamma) is closed, 12 (PESA) opens in two weeks.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final OrganizationRepository organizationRepository;
    private final RegistrationPeriodRepository registrationPeriodRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final EventRepository eventRepository;
    private final ArticleRepository articleRepository;
    private final PasswordEncoder passwordEncoder;

    /** Real inboxes for the live demo (Render erases the database on every restart, so they are re-created here). */
    @Value("${SEED_STUDENT_EMAIL:student@uep.edu.ph}")
    private String seedStudentEmail;

    @Value("${SEED_PIO_EMAIL:pio@uep.edu.ph}")
    private String seedPioEmail;

    @Override
    @Transactional
    public void run(String... args) {
        if (organizationRepository.count() > 0) {
            return;
        }
        log.info("Empty database: inserting demo data");
        List<Organization> orgs = organizationRepository.saveAll(List.of(
                org("Balangaw", "The official student publication of UEP.", "Non-Academic", "imgs/balangaw.jpg"),
                org("University Performing Arts Organization (UPAO)", "Promotes arts and culture through theater, dance and music.",
                        "Non-Academic", "imgs/upao.jpg"),
                org("Campus Ministry Organization (CMO)", "Faith-based student organization.", "Non-Academic",
                        "imgs/cmo.jpg"),
                org("Red Cross Youth", "Humanitarian and civic service organization.", "Civic", "imgs/redcross.jpg"),
                org("Eagle Scout Organization of Northern Samar (ESANAS)", "Scouting and leadership organization.",
                        "Civic", "imgs/esans.jpg"),
                org("Bayanihan Youth For Peace", "Peace advocacy organization.", "Civic", "imgs/bayanihan.png"),
                org("Upsilon Phi Sigma", "Academic fraternity.", "Academic", "imgs/upsilon.jpg"),
                org("CFC-Youth for Christ", "Christian youth organization.", "Civic", "imgs/cfc.jpg"),
                org("Leyte Samar Student Organization (LEYSAM)", "Regional student organization.", "Non-Academic",
                        "imgs/leysam.jpg"),
                org("Sinag ng Hilaga", "Cultural organization.", "Non-Academic", "imgs/sanag.jpg"),
                org("Kappa Nu Gamma", "Academic sorority.", "Academic", "imgs/kappa.jpg"),
                org("Physical Education Student Association (PESA)", "PE student organization.", "Academic",
                        "imgs/pesa.jpg")));

        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < orgs.size(); i++) {
            Organization o = orgs.get(i);
            if (i == 10) {
                period(o, now.minusDays(60), now.minusDays(10), "Recruitment closed");
            } else if (i == 11) {
                period(o, now.plusDays(14), now.plusDays(45), "Recruitment opens soon");
            } else {
                period(o, now.minusDays(30), now.plusDays(60), "Semester recruitment");
            }
        }

        Organization balangaw = orgs.get(0);
        Organization upao = orgs.get(1);
        Organization redCross = orgs.get(3);

        user("System Administrator", "000000", "admin@uep.edu.ph", "Admin@1234", Role.ADMIN, null);
        User editor = user("Juan Dela Cruz", "000001", "editorinchief@uep.edu.ph", "Editor@1234",
                Role.EDITOR_IN_CHIEF, balangaw);
        User pio = user("Maria Santos", "240124", seedPioEmail.trim().toLowerCase(), "Pio@12345", Role.PIO, balangaw);
        User redCrossPio = user("Mark Lopez", "240125", "pio.redcross@uep.edu.ph", "Pio@12345", Role.PIO, redCross);
        user("Test Student", "240123", seedStudentEmail.trim().toLowerCase(), "Student@1234", Role.STUDENT, null);
        User student2 = user("Ana Dimaculangan", "240126", "student2@uep.edu.ph", "Student@1234", Role.STUDENT, null);

        // Officers are user accounts linked to an organization with a position (organization_officers).
        LocalDateTime elected = now.minusMonths(5).truncatedTo(ChronoUnit.DAYS);
        balangaw.addOfficer(editor, "Editor-in-Chief", elected);
        balangaw.addOfficer(pio, "PIO", elected);
        redCross.addOfficer(redCrossPio, "President", elected);
        String[][] presidents = {
                {"1", "President", "Ana Reyes"}, {"1", "Vice President", "Carlo Mendoza"},
                {"2", "President", "Rose Bautista"}, {"4", "President", "Jose Ramos"},
                {"5", "President", "Liza Cruz"}, {"6", "President", "Ryan Tan"},
                {"7", "President", "Grace Villanueva"}, {"8", "President", "Paolo Mercado"},
                {"9", "President", "Nina Castillo"}, {"10", "President", "Sophia dela Rosa"},
                {"11", "President", "Marco Aquino"}};
        for (int i = 0; i < presidents.length; i++) {
            String name = presidents[i][2];
            User officer = user(name, String.format("23%04d", i + 1),
                    name.toLowerCase().replaceAll("[^a-z ]", "").trim().replace(' ', '.') + "@uep.edu.ph",
                    "Student@1234", Role.STUDENT, null);
            orgs.get(Integer.parseInt(presidents[i][0])).addOfficer(officer, presidents[i][1], elected);
        }
        organizationRepository.saveAll(orgs);

        application(student2, balangaw, ApplicationStatus.PENDING, null, null);
        application(student2, upao, ApplicationStatus.APPROVED, null, "Welcome to UPAO!");
        application(student2, redCross, ApplicationStatus.REJECTED, null, "Slots for this semester are full.");

        event("Org Fair 2026", "Meet every UEP organization in one place.", "UEP Gymnasium", now.plusDays(5), null);
        event("Balangaw Writing Workshop", "Basic news writing for new members.", "CAC Room 204", now.plusDays(9), balangaw);
        event("Blood Letting Drive", "Annual blood donation drive.", "UEP Medical Center", now.plusDays(16), redCross);

        article("UEP SORS is now live", "Students can now browse and apply to every organization online.",
                "News", editor, balangaw);
        article("How to apply to an organization", "Log in, open an organization, and press Apply while registration is open.",
                "Guide", pio, balangaw);
        log.info("Demo data inserted: {} organizations", orgs.size());
    }

    private Organization org(String name, String desc, String category, String logo) {
        Organization o = new Organization();
        o.setName(name);
        o.setDescription(desc);
        o.setCategory(category);
        o.setLogoUrl(logo);
        return o;
    }

    private void period(Organization o, LocalDateTime start, LocalDateTime end, String description) {
        RegistrationPeriod p = new RegistrationPeriod();
        p.setOrganization(o);
        p.setStartDate(start);
        p.setEndDate(end);
        p.setIsActive(true);
        p.setDescription(description);
        registrationPeriodRepository.save(p);
    }

    private User user(String name, String studentId, String email, String password, Role role, Organization org) {
        User u = new User();
        u.setFullName(name);
        u.setStudentId(studentId);
        u.setAge(21);
        u.setProgram(role == Role.STUDENT || role == Role.PIO ? "Bachelor of Science in Information Technology" : "Administration");
        u.setYearLevel(3);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(password));
        u.setRole(role);
        u.setIsVerified(true);
        u.setOrganization(org);
        return userRepository.save(u);
    }

    private void application(User student, Organization org, ApplicationStatus status, User reviewer, String notes) {
        Application a = new Application();
        a.setUser(student);
        a.setOrganization(org);
        a.setContactNumber("09171234567");
        a.setReasonForJoining("I want to develop my skills and serve the UEP community.");
        a.setSkills("Writing, photography and event planning.");
        a.setStatus(status);
        if (status != ApplicationStatus.PENDING) {
            a.setReviewedAt(LocalDateTime.now());
            a.setReviewedBy(reviewer);
            a.setReviewNotes(notes);
        }
        applicationRepository.save(a);
    }

    private void event(String title, String desc, String location, LocalDateTime when, Organization org) {
        Event e = new Event();
        e.setTitle(title);
        e.setDescription(desc);
        e.setLocation(location);
        e.setEventDate(when);
        e.setOrganization(org);
        eventRepository.save(e);
    }

    private void article(String title, String content, String category, User author, Organization org) {
        Article a = new Article();
        a.setTitle(title);
        a.setContent(content);
        a.setCategory(category);
        a.setAuthor(author);
        a.setOrganization(org);
        articleRepository.save(a);
    }
}
