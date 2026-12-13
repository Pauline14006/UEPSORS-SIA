package com.uep.sors.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Notification Service: delivers emails through Brevo.
 *
 * With RabbitMQ, {@link #deliver} is called by the queue listener; if it throws, the listener
 * container retries it 3 times and then routes the message to the Dead Letter Queue.
 * Without RabbitMQ, {@link #deliverWithRetry} applies the same rule in-process.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmailWorker {

    public static final int MAX_ATTEMPTS = 3;

    private final BrevoEmailClient brevo;
    private final DeadLetterStore deadLetters;

    @Value("${sors.email.retry-delay-ms:500}")
    private long retryDelayMs;

    public void deliver(EmailMessage message) {
        brevo.send(message);
        log.info("Email '{}' delivered to {}", message.type(), message.to());
    }

    /** Fallback path: up to 3 attempts, then the message is kept in the dead letter store. */
    public boolean deliverWithRetry(EmailMessage message) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                deliver(message);
                return true;
            } catch (Exception e) {
                log.warn("Email '{}' to {} failed (attempt {}/{}): {}", message.type(), message.to(),
                        attempt, MAX_ATTEMPTS, e.getMessage());
                if (attempt < MAX_ATTEMPTS) sleep(retryDelayMs * attempt);
            }
        }
        deadLetters.add(message, "Failed after " + MAX_ATTEMPTS + " attempts");
        log.error("Email '{}' to {} moved to dead letter store", message.type(), message.to());
        return false;
    }

    private static void sleep(long ms) {
        if (ms <= 0) return;
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}
