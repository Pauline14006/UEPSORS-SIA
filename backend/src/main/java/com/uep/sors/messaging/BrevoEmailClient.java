package com.uep.sors.messaging;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * The only class that talks to the external Brevo transactional email API.
 * Tests replace it with a Mockito mock, so no real email is sent during testing.
 */
@Component
public class BrevoEmailClient {

    private static final String BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";

    private final RestTemplate restTemplate;

    @Value("${brevo.api-key:}")
    private String apiKey;

    @Value("${brevo.sender.email:}")
    private String senderEmail;

    public BrevoEmailClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        this.restTemplate = new RestTemplate(factory);
    }

    /** Sends one email. Throws on any failure so the caller (queue or retry loop) can retry. */
    public void send(EmailMessage message) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("BREVO_API_KEY is not configured");
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("api-key", apiKey.trim());
        Map<String, Object> body = Map.of(
                "sender", Map.of("name", "UEP SORS", "email", senderEmail.trim()),
                "to", List.of(Map.of("email", message.to())),
                "subject", message.subject(),
                "htmlContent", message.html());
        restTemplate.postForObject(BREVO_API_URL, new HttpEntity<>(body, headers), String.class);
    }
}
