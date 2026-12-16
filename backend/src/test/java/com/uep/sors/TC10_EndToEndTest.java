package com.uep.sors;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uep.sors.entity.AuditLog;
import com.uep.sors.messaging.EmailMessage;
import com.uep.sors.repository.AuditLogRepository;
import com.uep.sors.repository.OrganizationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TC-10 (E2E / data mapping): student applies, PIO approves, the status event reaches both
 * subscribers: an audit row is written and an approval email is sent to the student.
 */
class TC10_EndToEndTest extends IntegrationTestBase {

    @Autowired OrganizationRepository organizationRepository;
    @Autowired AuditLogRepository auditLogRepository;
    @Autowired ObjectMapper objectMapper;

    @Test
    @Transactional
    @DisplayName("TC-10 Apply, approve, audit row written and email sent")
    void fullWorkflow() throws Exception {
        long balangaw = organizationRepository.findByNameContainingIgnoreCase("Balangaw").get(0).getId();

        String created = mvc.perform(post("/api/applications").header("Authorization", bearer("student@uep.edu.ph"))
                        .contentType(MediaType.APPLICATION_JSON).content(ApplicationJson.forOrg(balangaw)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode data = objectMapper.readTree(created).get("data");
        long applicationId = data.get("id").asLong();
        // Data mapping: identity fields come from users, not from the request body.
        assertThat(data.get("studentNumber").asText()).isEqualTo("240123");
        assertThat(data.get("organizationName").asText()).isEqualTo("Balangaw");

        mvc.perform(put("/api/applications/" + applicationId + "/approve").header("Authorization", bearer("pio@uep.edu.ph"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"reviewNotes\":\"Welcome aboard\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.reviewedByName").value("Maria Santos"));

        List<AuditLog> audit = auditLogRepository.findByEntityTypeAndEntityId("APPLICATION", applicationId);
        assertThat(audit).singleElement().satisfies(a -> {
            assertThat(a.getEventType()).isEqualTo("APPLICATION_APPROVED");
            assertThat(a.getActorName()).isEqualTo("Maria Santos");
        });

        ArgumentCaptor<EmailMessage> sent = ArgumentCaptor.forClass(EmailMessage.class);
        verify(brevo, atLeastOnce()).send(sent.capture());
        assertThat(sent.getAllValues()).anySatisfy(m -> {
            assertThat(m.to()).isEqualTo("student@uep.edu.ph");
            assertThat(m.type()).isEqualTo("APPLICATION_APPROVED");
        });

        mvc.perform(get("/api/applications/me").header("Authorization", bearer("student@uep.edu.ph")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("APPROVED"));
    }
}
