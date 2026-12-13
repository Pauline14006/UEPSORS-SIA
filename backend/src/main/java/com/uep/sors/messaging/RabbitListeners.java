package com.uep.sors.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;

/**
 * Queue consumers. Registered only by {@link RabbitConfig}, i.e. only when RabbitMQ is configured.
 * A listener that throws is retried 3 times (application.properties), then rejected,
 * which sends the message to the Dead Letter Queue.
 */
public class RabbitListeners {

    private final EmailWorker emailWorker;
    private final AuditLogger auditLogger;
    private final StatusEmailNotifier notifier;
    private final EventPublisher publisher;

    public RabbitListeners(EmailWorker emailWorker, AuditLogger auditLogger,
                           StatusEmailNotifier notifier, EventPublisher publisher) {
        this.emailWorker = emailWorker;
        this.auditLogger = auditLogger;
        this.notifier = notifier;
        this.publisher = publisher;
    }

    @RabbitListener(queues = MessagingTopology.EMAIL_QUEUE)
    public void onEmail(EmailMessage message) {
        emailWorker.deliver(message);
    }

    @RabbitListener(queues = MessagingTopology.STATUS_EMAIL_QUEUE)
    public void onStatusForEmail(ApplicationStatusEvent event) {
        notifier.toEmail(event).ifPresent(publisher::publishEmail);
    }

    @RabbitListener(queues = MessagingTopology.STATUS_AUDIT_QUEUE)
    public void onStatusForAudit(ApplicationStatusEvent event) {
        auditLogger.record(event);
    }
}
