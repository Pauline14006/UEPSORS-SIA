package com.uep.sors.messaging;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Fallback dead letter store, used only when RabbitMQ is not configured or not reachable.
 * With RabbitMQ, failed messages go to the real notification.email.dlq queue instead.
 */
@Component
public class DeadLetterStore {

    public record DeadLetter(String type, String recipient, String reason, LocalDateTime failedAt) { }

    private final List<DeadLetter> letters = new CopyOnWriteArrayList<>();

    public void add(EmailMessage message, String reason) {
        letters.add(new DeadLetter(message.type(), message.to(), reason, LocalDateTime.now()));
    }

    public List<DeadLetter> list() {
        return new ArrayList<>(letters);
    }

    public int size() {
        return letters.size();
    }
}
