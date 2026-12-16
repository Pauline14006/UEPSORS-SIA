package com.uep.sors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** TC-02 (Security / RBAC): the wrong role gets 403 Forbidden. */
class TC02_RbacTest extends IntegrationTestBase {

    @Test
    @DisplayName("TC-02 Student cannot create an organization (ADMIN only)")
    void studentGets403OnAdminEndpoint() throws Exception {
        mvc.perform(post("/api/organizations").header("Authorization", bearer("student@uep.edu.ph"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Hackers Club\",\"category\":\"Academic\"}"))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/admin/audit-logs").header("Authorization", bearer("student@uep.edu.ph")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("TC-02 PIO cannot decide on another organization's applications")
    void pioIsScopedToOwnOrganization() throws Exception {
        // Application #1 (seeded) belongs to Balangaw; pio.redcross@ manages Red Cross Youth.
        mvc.perform(put("/api/applications/1/approve").header("Authorization", bearer("pio.redcross@uep.edu.ph"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }
}
