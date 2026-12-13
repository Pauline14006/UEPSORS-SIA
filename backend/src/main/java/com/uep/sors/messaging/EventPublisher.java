package com.uep.sors.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Single entry point for asynchronous work.
 *
 * RabbitMQ configured: messages go to the broker and the API returns immediately.
 * RabbitMQ missing or unreachable: the same work runs in-process (graceful degradation),
 * so users are never blocked by a broker outage.
 */
@Slf4j
@Component
public class EventPublisher {

    private final ObjectProvider<RabbitTemplate> rabbit;
    private final EmailWorker emailWorker;
    private final AuditLogger auditLogger;
    private final StatusEmailNotifier statusEmailNotifier;
    private final boolean rabbitEnabled;

    public EventPublisher(ObjectProvider<RabbitTemplate> rabbit, EmailWorker emailWorker, AuditLogger auditLogger,
                          StatusEmailNotifier statusEmailNotifier,
                          @Value("${RABBITMQ_URL:}") String rabbitUrl) {
        this.rabbit = rabbit;
        this.emailWorker = emailWorker;
        this.auditLogger = auditLogger;
        this.statusEmailNotifier = statusEmailNotifier;
        this.rabbitEnabled = rabbitUrl != null && !rabbitUrl.isBlank();
    }

    public boolean isRabbitEnabled() {
        return rabbitEnabled;
    }

    /** Message Queuing: put an email on notification.email. */
    public boolean publishEmail(EmailMessage message) {
        if (rabbitEnabled) {
            try {
                rabbit.getObject().convertAndSend("", MessagingTopology.EMAIL_QUEUE, message);
                log.info("Queued email '{}' for {}", message.type(), message.to());
                return true;
            } catch (Exception e) {
                log.warn("RabbitMQ unavailable ({}); sending email directly", e.getMessage());
            }
        }
        return emailWorker.deliverWithRetry(message);
    }

    /** Publish-Subscribe: one event, delivered to every subscriber queue of the fanout exchange. */
    public void publishStatusChanged(ApplicationStatusEvent event) {
        if (rabbitEnabled) {
            try {
                rabbit.getObject().convertAndSend(MessagingTopology.STATUS_EXCHANGE, "", event);
                log.info("Published {} for application {}", event.eventType(), event.data().applicationId());
                return;
            } catch (Exception e) {
                log.warn("RabbitMQ unavailable ({}); notifying subscribers directly", e.getMessage());
            }
        }
        auditLogger.record(event);
        statusEmailNotifier.toEmail(event).ifPresent(emailWorker::deliverWithRetry);
    }
}
