package com.uep.sors;

import com.uep.sors.repository.OrganizationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TC-08 (Business rule): applying outside the registration window returns 400.
 * TC-09 (Business rule): a second active application to the same organization returns 400.
 */
class TC08_TC09_ApplicationRulesTest extends IntegrationTestBase {

    @Autowired OrganizationRepository organizationRepository;

    private long orgId(String name) {
        return organizationRepository.findByNameContainingIgnoreCase(name).get(0).getId();
    }

    @Test
    @Transactional
    @DisplayName("TC-08 Application outside the registration window is rejected")
    void closedWindowReturns400() throws Exception {
        mvc.perform(post("/api/applications").header("Authorization", bearer("student@uep.edu.ph"))
                        .contentType(MediaType.APPLICATION_JSON).content(ApplicationJson.forOrg(orgId("Kappa Nu Gamma"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message", containsString("Registration is currently closed")));
    }

    @Test
    @Transactional
    @DisplayName("TC-09 Duplicate application is rejected")
    void duplicateReturns400() throws Exception {
        String body = ApplicationJson.forOrg(orgId("Sinag ng Hilaga"));
        mvc.perform(post("/api/applications").header("Authorization", bearer("student@uep.edu.ph"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.fullName").value("Test Student"));

        mvc.perform(post("/api/applications").header("Authorization", bearer("student@uep.edu.ph"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("already have an active application")));
    }
}
