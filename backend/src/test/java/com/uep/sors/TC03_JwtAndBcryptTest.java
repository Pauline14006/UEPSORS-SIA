package com.uep.sors;

import com.uep.sors.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** TC-03 (Security): no token gets 401; a forged token gets 401; passwords are stored as bcrypt hashes. */
class TC03_JwtAndBcryptTest extends IntegrationTestBase {

    @Autowired PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("TC-03 Request without a JWT is rejected with 401")
    void noTokenGets401() throws Exception {
        mvc.perform(get("/api/applications/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/applications/me").header("Authorization", "Bearer not.a.real.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("TC-03 Passwords are stored as bcrypt hashes, never plain text")
    void passwordIsBcryptHash() {
        User u = userRepository.findByEmail("student@uep.edu.ph").orElseThrow();
        assertThat(u.getPassword()).startsWith("$2a$").isNotEqualTo("Student@1234");
        assertThat(passwordEncoder.matches("Student@1234", u.getPassword())).isTrue();
        assertThat(passwordEncoder.matches("wrong-password", u.getPassword())).isFalse();
    }
}
