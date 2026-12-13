package com.uep.sors;

import com.uep.sors.entity.User;
import com.uep.sors.messaging.BrevoEmailClient;
import com.uep.sors.repository.UserRepository;
import com.uep.sors.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Shared setup for integration tests.
 * - In-memory H2 database seeded by DataInitializer.
 * - REDIS_URL and RABBITMQ_URL forced empty: the in-memory cache and direct delivery paths are used.
 * - BrevoEmailClient (the external email API) is a Mockito mock: no real email is ever sent.
 */
@SpringBootTest(properties = {"REDIS_URL=", "RABBITMQ_URL="})
@AutoConfigureMockMvc
public abstract class IntegrationTestBase {

    @Autowired protected MockMvc mvc;
    @Autowired protected JwtService jwtService;
    @Autowired protected UserRepository userRepository;
    @MockBean protected BrevoEmailClient brevo;

    /** A valid JWT for a seeded account, exactly as the login endpoint would issue it. */
    protected String bearer(String email) {
        User u = userRepository.findByEmail(email).orElseThrow();
        return "Bearer " + jwtService.generateToken(u.getEmail(), u.getRole().name(), u.getOrganizationId());
    }
}
