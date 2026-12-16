package com.uep.sors.config;

import com.uep.sors.entity.*;
import com.uep.sors.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Demo data, inserted once into an empty database.
 * Registration windows are relative to today, so the demo always has open, closed and upcoming windows:
 * organizations 1 to 10 and 13 (The Pillar) are open, 11 (Kappa Nu Gamma) is closed, 12 (PESA) opens in two weeks.
 *
 * Every organization has exactly one officer account: an Editor-in-Chief for the publication (The Pillar),
 * a PIO for every other organization. Accounts with made-up @uep.edu.ph inboxes are marked as demo accounts,
 * so they sign in without a one-time code; the two SEED_*_EMAIL accounts use real inboxes and get one.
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
    private final ObjectMapper objectMapper;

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
                org("Balangaw", "UEP Main’s first recognized LGBTQIA+ student organization.", "Non-Academic", "imgs/balangaw.jpg"),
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
                        "imgs/pesa.jpg"),
                org("The Pillar", "The official student publication of UEP Main.", Organization.PUBLICATION,
                        "imgs/pillar.jpg")));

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
        Organization pillar = orgs.get(12);
        LocalDate elected = now.toLocalDate().minusMonths(5);

        user("System Administrator", null, "admin@uep.edu.ph", "Admin@1234", Role.ADMIN, null);
        user("Test Student", "240123", seedStudentEmail.trim().toLowerCase(), "Student@1234", Role.STUDENT, null);
        User student2 = user("Ana Dimaculangan", "240126", "student2@uep.edu.ph", "Student@1234", Role.STUDENT, null);

        // One officer account per organization (organization_officers lists them with their position).
        Map<Organization, User> reviewers = new HashMap<>();
        User editor = officer("Juan Dela Cruz", "240127", "editorinchief@uep.edu.ph", "Editor@1234",
                Role.EDITOR_IN_CHIEF, pillar, elected);
        reviewers.put(pillar, editor);
        reviewers.put(balangaw, officer("Maria Santos", "240124", seedPioEmail.trim().toLowerCase(), "Pio@12345", Role.PIO, balangaw, elected));
        reviewers.put(redCross, officer("Mark Lopez", "240125", "pio.redcross@uep.edu.ph", "Pio@12345", Role.PIO, redCross, elected));
        String[][] pios = {
                {"1", "Bea Flores", "upao"}, {"2", "Joshua Garcia", "cmo"}, {"4", "Kyla Ramirez", "esanas"},
                {"5", "Miguel Navarro", "bayanihan"}, {"6", "Rafael Lim", "upsilon"}, {"7", "Daniel Santiago", "cfc"},
                {"8", "Camille Ocampo", "leysam"}, {"9", "Andrea Salazar", "sinag"}, {"10", "Bianca Rivera", "kappa"},
                {"11", "Jerome Pascual", "pesa"}};
        for (int i = 0; i < pios.length; i++) {
            Organization org = orgs.get(Integer.parseInt(pios[i][0]));
            reviewers.put(org, officer(pios[i][1], String.valueOf(240128 + i), "pio." + pios[i][2] + "@uep.edu.ph", "Pio@12345", Role.PIO,
                    org, elected));
        }

        // Other officers are ordinary student accounts listed with a position.
        String[][] presidents = {
                {"1", "President", "Ana Reyes"}, {"1", "Vice President", "Carlo Mendoza"},
                {"2", "President", "Rose Bautista"}, {"4", "President", "Jose Ramos"},
                {"5", "President", "Liza Cruz"}, {"6", "President", "Ryan Tan"},
                {"7", "President", "Grace Villanueva"}, {"8", "President", "Paolo Mercado"},
                {"9", "President", "Nina Castillo"}, {"10", "President", "Sophia dela Rosa"},
                {"11", "President", "Marco Aquino"}, {"0", "President", "Kim Bernardo"},
                {"3", "President", "Ella Fernandez"}};
        for (int i = 0; i < presidents.length; i++) {
            String name = presidents[i][2];
            User officer = user(name, String.format("23%04d", i + 1),
                    name.toLowerCase().replaceAll("[^a-z ]", "").trim().replace(' ', '.') + "@uep.edu.ph",
                    "Student@1234", Role.STUDENT, null);
            orgs.get(Integer.parseInt(presidents[i][0])).addOfficer(officer, presidents[i][1], elected);
        }
        organizationRepository.saveAll(orgs);

        // Sample students and 20 applications in every status, so the panel's SQL queries return real rows.
        Organization cmo = orgs.get(2);
        Organization cfc = orgs.get(7);
        User s1 = student("Angelica Bautista", "250101", "Bachelor of Science in Nursing", 2, LocalDate.of(2006, 2, 14));
        User s2 = student("Christian Dela Paz", "250102", "Bachelor of Science in Information Technology", 3, LocalDate.of(2005, 7, 3));
        User s3 = student("Jasmine Villareal", "250103", "Bachelor of Science in Development Communication", 1, LocalDate.of(2007, 5, 21));
        User s4 = student("Mark Anthony Sabado", "250104", "Bachelor of Science in Civil Engineering", 4, LocalDate.of(2004, 11, 9));
        User s5 = student("Rhea Mae Lagrimas", "250105", "Bachelor of Science in Accountancy", 2, LocalDate.of(2006, 1, 30));
        User s6 = student("John Carlo Abenoja", "250106", "Bachelor of Science in Criminology", 3, LocalDate.of(2005, 9, 12));
        User s7 = student("Kristine Joy Pacheco", "250107", "Bachelor of Secondary Education major in English", 1, LocalDate.of(2007, 3, 8));
        User s8 = student("Nathaniel Ebuen", "250108", "Bachelor of Science in Biology", 2, LocalDate.of(2006, 8, 25));
        User s9 = student("Shaira Mae Tan", "250109", "Bachelor of Elementary Education", 4, LocalDate.of(2004, 4, 17));
        User s10 = student("Vincent Lagdameo", "250110", "Bachelor of Secondary Education major in Mathematics", 3, LocalDate.of(2005, 12, 2));

        application(student2, balangaw, ApplicationStatus.PENDING, reviewers, null, 3);
        application(student2, upao, ApplicationStatus.APPROVED, reviewers, "Welcome to UPAO!", 20);
        application(student2, redCross, ApplicationStatus.REJECTED, reviewers, "Slots for this semester are full.", 18);
        application(s1, balangaw, ApplicationStatus.PENDING, reviewers, null, 2);
        application(s1, redCross, ApplicationStatus.APPROVED, reviewers, "Welcome to Red Cross Youth!", 15);
        application(s2, pillar, ApplicationStatus.PENDING, reviewers, null, 4);
        application(s2, upao, ApplicationStatus.REJECTED, reviewers, "Please attend the audition first.", 12);
        application(s3, pillar, ApplicationStatus.APPROVED, reviewers, "Welcome to The Pillar!", 14);
        application(s3, balangaw, ApplicationStatus.WITHDRAWN, reviewers, null, 10);
        application(s4, redCross, ApplicationStatus.PENDING, reviewers, null, 1);
        application(s5, cfc, ApplicationStatus.APPROVED, reviewers, "Welcome to CFC-Youth for Christ!", 16);
        application(s5, cmo, ApplicationStatus.PENDING, reviewers, null, 5);
        application(s6, redCross, ApplicationStatus.REJECTED, reviewers, "Please complete the first aid orientation first.", 11);
        application(s7, upao, ApplicationStatus.PENDING, reviewers, null, 6);
        application(s7, balangaw, ApplicationStatus.APPROVED, reviewers, "Welcome to Balangaw!", 13);
        application(s8, cmo, ApplicationStatus.WITHDRAWN, reviewers, null, 9);
        application(s9, balangaw, ApplicationStatus.PENDING, reviewers, null, 2);
        application(s9, upao, ApplicationStatus.APPROVED, reviewers, "Welcome to UPAO!", 17);
        application(s10, cfc, ApplicationStatus.REJECTED, reviewers, "Slots for this semester are full.", 8);
        application(s10, pillar, ApplicationStatus.WITHDRAWN, reviewers, null, 7);

        event("Org Fair 2026", "Meet every UEP organization in one place.", "UEP Gymnasium", now.plusDays(5), null);
        event("The Pillar Writing Workshop", "Basic news writing for new contributors.", "CAC Room 204", now.plusDays(9), pillar);
        event("Balangaw General Assembly", "Meeting for members and new applicants.", "UEP Hostel Function Hall", now.plusDays(12), balangaw);
        event("Blood Letting Drive", "Annual blood donation drive.", "UEP Medical Center", now.plusDays(16), redCross);

        seedArticles(editor, orgs);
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
        if (role != Role.ADMIN) { // the administrator is not a student, so it has no student details
            int n = Math.abs(name.hashCode());
            u.setBirthDate(LocalDate.of(2004, 1 + n % 12, 1 + n % 28));
            u.setProgram(role == Role.EDITOR_IN_CHIEF ? "Bachelor of Science in Development Communication"
                    : "Bachelor of Science in Information Technology");
            u.setYearLevel(3);
        }
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(password));
        u.setRole(role);
        u.setIsVerified(true);
        u.setOrganization(org);
        boolean realInbox = email.equals(seedStudentEmail.trim().toLowerCase()) || email.equals(seedPioEmail.trim().toLowerCase());
        u.setDemoAccount(!realInbox);
        return userRepository.save(u);
    }

    /** An organization’s officer account (PIO or Editor-in-Chief), also listed among its officers. */
    private User officer(String name, String studentId, String email, String password, Role role, Organization org,
                         LocalDate elected) {
        User u = user(name, studentId, email, password, role, org);
        org.addOfficer(u, role.officerTitle(), elected);
        return u;
    }

    /** A sample student account (demo account: signs in without a code). */
    private User student(String name, String studentId, String program, int yearLevel, LocalDate birthDate) {
        User u = user(name, studentId, name.toLowerCase().replaceAll("[^a-z ]", "").trim().replace(' ', '.') + "@uep.edu.ph",
                "Student@1234", Role.STUDENT, null);
        u.setProgram(program);
        u.setYearLevel(yearLevel);
        u.setBirthDate(birthDate);
        return userRepository.save(u);
    }

    /** A sample application submitted some days ago; approved and rejected ones were reviewed two days later. */
    private void application(User student, Organization org, ApplicationStatus status, Map<Organization, User> reviewers,
                             String notes, int daysAgo) {
        LocalDateTime submitted = LocalDateTime.now().minusDays(daysAgo).withHour(9).withMinute(0).withSecond(0).withNano(0);
        User reviewer = reviewers.get(org);
        Application a = new Application();
        a.setUser(student);
        a.setOrganization(org);
        a.setContactNumber("09171234567");
        a.setReasonForJoining("I want to develop my skills and serve the UEP community.");
        a.setSkills("Writing, photography and event planning.");
        a.setStatus(status);
        a.setSubmittedAt(submitted);
        if (status == ApplicationStatus.APPROVED || status == ApplicationStatus.REJECTED) {
            a.setReviewedAt(submitted.plusDays(2).withHour(14));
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

    /**
     * News stories from seed/articles.json: stories the organizations first posted (most on their
     * official Facebook pages), kept word for word with their original date and a link back to the post.
     * They are saved under the Editor-in-Chief's account and belong to the organization that posted them.
     */
    private void seedArticles(User editor, List<Organization> orgs) {
        try (InputStream in = new ClassPathResource("seed/articles.json").getInputStream()) {
            List<SeedArticle> items = objectMapper.readValue(in, new TypeReference<>() { });
            for (SeedArticle s : items) {
                Article a = new Article();
                a.setTitle(s.title());
                a.setContent(s.content());
                a.setCategory(s.category());
                a.setImageUrl(s.imageUrl());
                a.setSourceUrl(s.sourceUrl());
                a.setPublishedAt(s.publishedOn().atTime(8, 0));
                a.setAuthor(editor);
                a.setOrganization(s.organization() == null ? null : orgs.stream()
                        .filter(o -> o.getName().equals(s.organization())).findFirst()
                        .orElseThrow(() -> new IllegalStateException("seed/articles.json: unknown organization " + s.organization())));
                articleRepository.save(a);
            }
            log.info("Seeded {} news articles", items.size());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read seed/articles.json", e);
        }
    }

    /** One entry of seed/articles.json. */
    record SeedArticle(String organization, String title, String category, LocalDate publishedOn,
                       String sourceUrl, String imageUrl, String content) { }
}
