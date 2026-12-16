package com.uep.sors;

import com.uep.sors.repository.AuditLogRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TC-13 (My Account): a student who shifts programs updates their own details, the change is
 * audited, student ID and email stay fixed, and a password change needs the current password.
 * Each test rolls back, so the seeded accounts are unchanged for the other tests.
 */
@Transactional
class TC13_MyAccountTest extends IntegrationTestBase {

    static final String STUDENT = "student2@uep.edu.ph";
    static final String NURSING = "Bachelor of Science in Nursing";

    @Autowired AuditLogRepository auditLogRepository;
    @Autowired PasswordEncoder passwordEncoder;

    private ResultActions putJson(String url, String who, String json) throws Exception {
        return mvc.perform(put(url).header("Authorization", bearer(who))
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    @DisplayName("TC-13 A student who shifts programs can update program and year level")
    void shiftProgram() throws Exception {
        long auditsBefore = auditLogRepository.count();
        putJson("/api/auth/me", STUDENT, """
                {"fullName": "Ana Dimaculangan", "program": "%s", "yearLevel": 2, "birthDate": "2005-03-10"}""".formatted(NURSING))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.program").value(NURSING))
                .andExpect(jsonPath("$.data.yearLevel").value(2));
        mvc.perform(get("/api/auth/me").header("Authorization", bearer(STUDENT)))
                .andExpect(jsonPath("$.data.program").value(NURSING))
                .andExpect(jsonPath("$.data.studentId").value("240126"));
        assertThat(auditLogRepository.count()).isEqualTo(auditsBefore + 1);
        assertThat(auditLogRepository.findAll()).anyMatch(a -> "PROFILE_UPDATED".equals(a.getEventType())
                && a.getDetails().contains("program from"));
    }

    @Test
    @DisplayName("TC-13 Profile changes follow the sign-up rules, field by field")
    void profileRules() throws Exception {
        putJson("/api/auth/me", STUDENT, """
                {"fullName": "Ana", "program": "BS Nursing", "yearLevel": 9, "birthDate": "2005-03-10"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.fullName").exists())
                .andExpect(jsonPath("$.errors.program").value("Choose your program from the list"))
                .andExpect(jsonPath("$.errors.yearLevel").value("Choose your year level"));
        putJson("/api/auth/me", STUDENT, """
                {"fullName": "Ana Dimaculangan", "yearLevel": 2, "birthDate": "2005-03-10"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.program").value("Choose your program"));
    }

    @Test
    @DisplayName("TC-13 Student ID and email cannot be changed from My Account")
    void idAndEmailStayFixed() throws Exception {
        putJson("/api/auth/me", STUDENT, """
                {"fullName": "Ana Dimaculangan", "program": "%s", "yearLevel": 3, "birthDate": "2005-03-10",
                 "studentId": "999999", "email": "someone.else@gmail.com"}""".formatted(NURSING))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.studentId").value("240126"))
                .andExpect(jsonPath("$.data.email").value(STUDENT));
    }

    @Test
    @DisplayName("TC-13 Changing the password needs the current password and the same rules")
    void changePassword() throws Exception {
        putJson("/api/auth/me/password", STUDENT, """
                {"currentPassword": "Wrong@123", "newPassword": "Newpass@2026", "confirmPassword": "Newpass@2026"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.currentPassword").value("Current password is incorrect"));
        putJson("/api/auth/me/password", STUDENT, """
                {"currentPassword": "Student@1234", "newPassword": "short", "confirmPassword": "short"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.newPassword").value("Password must be at least 8 characters"));
        putJson("/api/auth/me/password", STUDENT, """
                {"currentPassword": "Student@1234", "newPassword": "Newpass@2026", "confirmPassword": "Newpass@2027"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.confirmPassword").value("Passwords do not match"));
        putJson("/api/auth/me/password", STUDENT, """
                {"currentPassword": "Student@1234", "newPassword": "Newpass@2026", "confirmPassword": "Newpass@2026"}""")
                .andExpect(status().isOk());
        assertThat(passwordEncoder.matches("Newpass@2026",
                userRepository.findByEmail(STUDENT).orElseThrow().getPassword())).isTrue();
    }

    @Test
    @DisplayName("TC-13 Staff accounts can fix their name without a program")
    void staffNameOnly() throws Exception {
        putJson("/api/auth/me", "admin@uep.edu.ph", """
                {"fullName": "System Administrator Two"}""")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("System Administrator Two"));
    }

    @Test
    @DisplayName("TC-13 My Account needs a login")
    void needsLogin() throws Exception {
        mvc.perform(put("/api/auth/me").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }
}
