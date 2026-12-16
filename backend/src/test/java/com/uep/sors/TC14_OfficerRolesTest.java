package com.uep.sors;

import com.uep.sors.entity.Organization;
import com.uep.sors.entity.Role;
import com.uep.sors.repository.AuditLogRepository;
import com.uep.sors.repository.OrganizationRepository;
import com.uep.sors.validation.EmailDomainChecker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TC-14 (Roles): every organization has exactly one officer account. The publication (The Pillar)
 * gets an Editor-in-Chief, every other organization a PIO; each officer only manages their own
 * organization, and the Editor-in-Chief may also post campus-wide news. Each test rolls back.
 */
@Transactional
class TC14_OfficerRolesTest extends IntegrationTestBase {

    static final String ADMIN = "admin@uep.edu.ph";
    static final String EDITOR = "editorinchief@uep.edu.ph";
    static final String BALANGAW_PIO = "pio@uep.edu.ph";

    @Autowired OrganizationRepository organizationRepository;
    @Autowired AuditLogRepository auditLogRepository;
    @MockBean EmailDomainChecker emailDomainChecker;

    @BeforeEach
    void dns() {
        when(emailDomainChecker.canReceiveMail(anyString())).thenReturn(true);
    }

    private Organization org(String name) {
        return organizationRepository.findAll().stream().filter(o -> o.getName().equals(name)).findFirst().orElseThrow();
    }

    private ResultActions createOfficer(String studentId, String email, Long orgId) throws Exception {
        return mvc.perform(post("/api/auth/create-officer").header("Authorization", bearer(ADMIN))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"fullName": "Lara Gomez", "studentId": "%s", "birthDate": "2006-06-15",
                         "program": "Bachelor of Science in Development Communication", "yearLevel": 2,
                         "email": "%s", "password": "Officer@2026", "organizationId": %d}"""
                        .formatted(studentId, email, orgId)));
    }

    private ResultActions postArticle(String who, Long orgId) throws Exception {
        return mvc.perform(post("/api/articles").header("Authorization", bearer(who))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\": \"Test story\", \"content\": \"Text\", \"category\": \"News\", \"organizationId\": "
                        + orgId + "}"));
    }

    @Test
    @DisplayName("TC-14 Balangaw is not the publication; The Pillar is, and its officer is the Editor-in-Chief")
    void seededOrganizationsAndOfficers() {
        Organization balangaw = org("Balangaw");
        assertThat(balangaw.getDescription()).contains("LGBTQIA+");
        assertThat(balangaw.isPublication()).isFalse();
        Organization pillar = org("The Pillar");
        assertThat(pillar.isPublication()).isTrue();
        assertThat(userRepository.findByEmail(EDITOR).orElseThrow().getOrganizationId()).isEqualTo(pillar.getId());

        // Every organization has exactly one officer account, of the right kind, also in its officer list.
        for (Organization o : organizationRepository.findAll()) {
            var accounts = userRepository.findAll().stream()
                    .filter(u -> u.getRole().isOrganizationOfficer() && o.getId().equals(u.getOrganizationId())).toList();
            assertThat(accounts).as(o.getName()).hasSize(1);
            assertThat(accounts.get(0).getRole()).as(o.getName()).isEqualTo(o.officerRole());
            assertThat(o.getOfficerNames()).as(o.getName())
                    .contains(o.officerRole().officerTitle() + ": " + accounts.get(0).getFullName());
        }
    }

    @Test
    @DisplayName("TC-14 The admin creates an Editor-in-Chief for a publication and a PIO for any other organization")
    void officerRoleFollowsOrganization() throws Exception {
        Organization paper = new Organization();
        paper.setName("The Test Gazette");
        paper.setCategory(Organization.PUBLICATION);
        paper = organizationRepository.save(paper);
        Organization club = new Organization();
        club.setName("Chess Club");
        club.setCategory("Academic");
        club = organizationRepository.save(club);
        long auditsBefore = auditLogRepository.count();

        createOfficer("250001", "lara.gomez@gmail.com", paper.getId()).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Editor-in-Chief account created for The Test Gazette."));
        createOfficer("250002", "lara.gomez2@gmail.com", club.getId()).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("PIO account created for Chess Club."));

        assertThat(userRepository.findByEmail("lara.gomez@gmail.com").orElseThrow().getRole()).isEqualTo(Role.EDITOR_IN_CHIEF);
        assertThat(userRepository.findByEmail("lara.gomez2@gmail.com").orElseThrow().getRole()).isEqualTo(Role.PIO);
        assertThat(organizationRepository.findById(club.getId()).orElseThrow().getOfficerNames()).containsExactly("PIO: Lara Gomez");
        assertThat(auditLogRepository.count()).isEqualTo(auditsBefore + 2);
    }

    @Test
    @DisplayName("TC-14 An organization cannot get a second officer account")
    void oneOfficerPerOrganization() throws Exception {
        createOfficer("250003", "second.pio@gmail.com", org("Balangaw").getId()).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.organizationId").value("Balangaw already has a PIO: Maria Santos"));
        createOfficer("250004", "second.editor@gmail.com", org("The Pillar").getId()).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.organizationId")
                        .value("The Pillar already has an Editor-in-Chief: Juan Dela Cruz"));
        assertThat(userRepository.findByEmail("second.pio@gmail.com")).isEmpty();
    }

    @Test
    @DisplayName("TC-14 The Editor-in-Chief reviews only The Pillar's applications")
    void editorReviewsOnlyThePillar() throws Exception {
        mvc.perform(get("/api/applications/organization/" + org("The Pillar").getId()).header("Authorization", bearer(EDITOR)))
                .andExpect(status().isOk());
        mvc.perform(get("/api/applications/organization/" + org("Balangaw").getId()).header("Authorization", bearer(EDITOR)))
                .andExpect(status().isForbidden());
        // Application #1 (seeded) is to Balangaw.
        mvc.perform(put("/api/applications/1/approve").header("Authorization", bearer(EDITOR))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("TC-14 The Editor-in-Chief posts for The Pillar or campus-wide; a PIO only for their organization")
    void publishingScope() throws Exception {
        Long pillar = org("The Pillar").getId();
        Long balangaw = org("Balangaw").getId();
        postArticle(EDITOR, null).andExpect(status().isOk()).andExpect(jsonPath("$.organizationId").doesNotExist());
        postArticle(EDITOR, pillar).andExpect(status().isOk()).andExpect(jsonPath("$.organizationId").value(pillar));
        postArticle(EDITOR, balangaw).andExpect(status().isForbidden());
        // A PIO's article always goes to their own organization, whatever is sent.
        postArticle(BALANGAW_PIO, null).andExpect(status().isOk()).andExpect(jsonPath("$.organizationId").value(balangaw));
        postArticle(BALANGAW_PIO, pillar).andExpect(status().isOk()).andExpect(jsonPath("$.organizationId").value(balangaw));
    }

    @Test
    @DisplayName("TC-14 Demo officer accounts sign in without a code; real inboxes still get one")
    void demoAccountsSkipTheCode() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"pio.upao@uep.edu.ph\",\"password\":\"Pio@12345\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
        verify(brevo, never()).send(any());

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + BALANGAW_PIO + "\",\"password\":\"Pio@12345\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Credentials verified. OTP sent to your email."));
    }
}
