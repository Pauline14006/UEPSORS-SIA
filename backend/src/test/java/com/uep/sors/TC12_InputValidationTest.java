package com.uep.sors;

import com.uep.sors.validation.EmailDomainChecker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TC-12 (input validation): sign-up, PIO and application forms reject bad input field by field,
 * programs must come from the official UEP list, and login codes are only sent to an email domain
 * that can receive mail. The DNS lookup is mocked: "gmial.com" has no mail server, others do.
 */
@TestPropertySource(properties = "RATE_LIMIT_PER_MINUTE=1000")
class TC12_InputValidationTest extends IntegrationTestBase {

    static final String BSIT = "Bachelor of Science in Information Technology";

    @MockBean EmailDomainChecker emailDomainChecker;

    @BeforeEach
    void dns() {
        when(emailDomainChecker.canReceiveMail(anyString())).thenReturn(true);
        when(emailDomainChecker.canReceiveMail("gmial.com")).thenReturn(false);
    }

    private ResultActions register(String fullName, String studentId, Object age, String program, Object year,
                                   String email, String password, String confirm) throws Exception {
        String json = """
                {"fullName": %s, "studentId": %s, "birthDate": %s, "program": %s, "yearLevel": %s,
                 "email": %s, "password": %s, "confirmPassword": %s}"""
                .formatted(q(fullName), q(studentId), birthDate(age), q(program), year, q(email), q(password), q(confirm));
        return mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    /** The sign-up form sends a birth date; the tests give an age, turned into a matching birth date. */
    private static String birthDate(Object age) {
        return age == null ? "null" : q(java.time.LocalDate.now().minusYears((Integer) age).minusDays(1).toString());
    }

    private static String q(String s) { return s == null ? "null" : "\"" + s + "\""; }

    @Test
    @DisplayName("TC-12 An empty sign-up form marks every required field")
    void emptyFormMarksEachField() throws Exception {
        register("", "", null, "", null, "", "", "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors", aMapWithSize(8)))
                .andExpect(jsonPath("$.errors.fullName").value("Enter your full name"))
                .andExpect(jsonPath("$.errors.studentId").value("Enter your student ID"))
                .andExpect(jsonPath("$.errors.email").value("Enter your email address"));
    }

    @Test
    @DisplayName("TC-12 Wrong formats get a specific reason per field")
    void wrongFormatsExplainTheProblem() throws Exception {
        register("Juan123", "12a45", 12, "BSIT", 9, "juan@@gmail", "Secret@123", "Secret@123")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.fullName").value("Enter your first and last name using letters only"))
                .andExpect(jsonPath("$.errors.studentId").value("Student ID must be exactly 6 digits"))
                .andExpect(jsonPath("$.errors.birthDate").value("You must be at least 16 years old"))
                .andExpect(jsonPath("$.errors.program").value("Choose your program from the list"))
                .andExpect(jsonPath("$.errors.yearLevel").value("Choose your year level"))
                .andExpect(jsonPath("$.errors.email").value(startsWith("Enter a valid email address")));
    }

    @Test
    @DisplayName("TC-12 An email domain that cannot receive mail is rejected before any code is sent")
    void undeliverableEmailDomain() throws Exception {
        register("Juan Dela Cruz", "250001", 19, BSIT, 1, "juan@gmial.com", "Secret@123", "Secret@123")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value(containsString("cannot receive email")));
    }

    @Test
    @DisplayName("TC-12 Password rules and confirmation point at their own fields")
    void passwordFields() throws Exception {
        register("Juan Dela Cruz", "250002", 19, BSIT, 1, "juan.cruz@gmail.com", "secret123", "secret123")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").value("Add at least one uppercase letter"));
        register("Juan Dela Cruz", "250002", 19, BSIT, 1, "juan.cruz@gmail.com", "Secret@123", "Secret@124")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.confirmPassword").value("Passwords do not match"));
    }

    @Test
    @DisplayName("TC-12 A student ID or email that is already registered is marked on its field")
    void duplicatesAreMarked() throws Exception {
        register("Juan Dela Cruz", "240123", 19, BSIT, 1, "new.student@gmail.com", "Secret@123", "Secret@123")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.studentId").value("This student ID is already registered"));
        register("Juan Dela Cruz", "250003", 19, BSIT, 1, "student2@uep.edu.ph", "Secret@123", "Secret@123")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value(startsWith("This email is already registered")));
    }

    @Test
    @DisplayName("TC-12 A valid sign-up with an official program is accepted and a code is sent")
    void validSignUp() throws Exception {
        register("María Ñiña Dela Cruz", "250004", 19, BSIT, 1, "maria.delacruz@gmail.com", "Secret@123", "Secret@123")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("TC-12 The program list is public and matches the official UEP colleges")
    void programListIsPublic() throws Exception {
        mvc.perform(get("/api/programs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(9)))
                .andExpect(jsonPath("$.data[?(@.college == 'College of Science')].programs[*]", hasItem(BSIT)));
    }

    @Test
    @DisplayName("TC-12 The application form gets the student's details from their account")
    void profileForApplicationForm() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", bearer("student2@uep.edu.ph")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.studentId").value("240126"))
                .andExpect(jsonPath("$.data.program").value(BSIT));
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("TC-12 The application form marks a bad mobile number and Facebook link")
    void applicationFields() throws Exception {
        String json = """
                {"organizationId": 2, "contactNumber": "12345678901", "reasonForJoining": "I love the performing arts.",
                 "skills": "Singing and stage design.", "facebookLink": "my profile"}""";
        mvc.perform(post("/api/applications").header("Authorization", bearer("student@uep.edu.ph"))
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.contactNumber").value("Enter an 11-digit mobile number starting with 09"))
                .andExpect(jsonPath("$.errors.facebookLink").value(startsWith("Paste your Facebook profile link")));
    }

    @Test
    @DisplayName("TC-12 The admin's Create Officer Account form follows the same rules")
    void createPioRules() throws Exception {
        String json = """
                {"fullName": "Pia", "studentId": "1", "birthDate": "2005-01-01", "program": "Computer Science", "yearLevel": 2,
                 "email": "pia@gmial.com", "password": "Secret@123", "organizationId": 1}""";
        mvc.perform(post("/api/auth/create-officer").header("Authorization", bearer("admin@uep.edu.ph"))
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.fullName").exists())
                .andExpect(jsonPath("$.errors.studentId").exists())
                .andExpect(jsonPath("$.errors.program").exists())
                .andExpect(jsonPath("$.errors.email").value(containsString("cannot receive email")));
    }
}
