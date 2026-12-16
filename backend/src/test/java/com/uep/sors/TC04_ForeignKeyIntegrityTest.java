package com.uep.sors;

import com.uep.sors.entity.Application;
import com.uep.sors.entity.Organization;
import com.uep.sors.entity.OrganizationOfficer;
import com.uep.sors.entity.User;
import com.uep.sors.repository.ApplicationRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** TC-04 (DB integrity): an application that points to a non-existent organization is rejected. */
class TC04_ForeignKeyIntegrityTest extends IntegrationTestBase {

    @Autowired ApplicationRepository applicationRepository;
    @Autowired EntityManager entityManager;

    @Test
    @Transactional
    @DisplayName("TC-04 Database foreign key rejects an invalid organization_id")
    void databaseRejectsInvalidForeignKey() {
        User student = userRepository.findByEmail("student@uep.edu.ph").orElseThrow();
        Application a = new Application();
        a.setUser(student);
        a.setOrganization(entityManager.getReference(Organization.class, 9999L));
        a.setContactNumber("09171234567");
        a.setReasonForJoining("Testing the foreign key constraint.");
        assertThatThrownBy(() -> applicationRepository.saveAndFlush(a))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @Transactional
    @DisplayName("TC-04 API returns 404 for an application to a non-existent organization")
    void apiRejectsUnknownOrganization() throws Exception {
        mvc.perform(post("/api/applications").header("Authorization", bearer("student@uep.edu.ph"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ApplicationJson.forOrg(9999L)))
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @DisplayName("TC-04 A user cannot hold two officer positions in the same organization")
    void officerUniquePerUserAndOrganization() {
        // Seeded: Maria Santos (pio@uep.edu.ph) is already the PIO of Balangaw.
        User pio = userRepository.findByEmail("pio@uep.edu.ph").orElseThrow();
        Organization balangaw = pio.getOrganization();
        assertThatThrownBy(() -> {
            entityManager.persist(new OrganizationOfficer(balangaw, pio, "Treasurer", java.time.LocalDate.now()));
            entityManager.flush();
        })
                .isInstanceOf(org.hibernate.exception.ConstraintViolationException.class);
    }
}
