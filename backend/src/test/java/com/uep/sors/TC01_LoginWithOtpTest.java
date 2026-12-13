package com.uep.sors;

import com.uep.sors.entity.OtpCode;
import com.uep.sors.messaging.EmailMessage;
import com.uep.sors.repository.OtpRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** TC-01 (Unit / Login): correct password sends an OTP; the correct OTP returns 200 and a JWT. */
class TC01_LoginWithOtpTest extends IntegrationTestBase {

    @Autowired OtpRepository otpRepository;

    @Test
    @DisplayName("TC-01 Login with OTP returns a JWT")
    void loginWithOtpReturnsJwt() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"student@uep.edu.ph\",\"password\":\"Student@1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Credentials verified. OTP sent to your email."));

        ArgumentCaptor<EmailMessage> sent = ArgumentCaptor.forClass(EmailMessage.class);
        verify(brevo, atLeastOnce()).send(sent.capture());
        assertThat(sent.getValue().to()).isEqualTo("student@uep.edu.ph");
        assertThat(sent.getValue().type()).isEqualTo("OTP_LOGIN");

        OtpCode otp = otpRepository.findLatestValid("student@uep.edu.ph", OtpCode.OtpType.LOGIN).orElseThrow();

        mvc.perform(post("/api/auth/verify-login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"student@uep.edu.ph\",\"otp\":\"" + otp.getCode() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }
}
