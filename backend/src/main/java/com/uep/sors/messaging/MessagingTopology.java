package com.uep.sors.messaging;

/** Names of every RabbitMQ exchange and queue used by UEP SORS. */
public final class MessagingTopology {

    private MessagingTopology() { }

    /** Point-to-point queue consumed by the Email Worker (Message Queuing pattern). */
    public static final String EMAIL_QUEUE = "notification.email";

    /** Dead letter exchange and queue: messages that failed every retry end up here. */
    public static final String DEAD_LETTER_EXCHANGE = "sors.dlx";
    public static final String EMAIL_DLQ = "notification.email.dlq";

    /** Fanout exchange for the Publish-Subscribe pattern. */
    public static final String STATUS_EXCHANGE = "application.status.changed";
    /** Subscriber 1: turns a status event into an email. */
    public static final String STATUS_EMAIL_QUEUE = "application.status.email";
    /** Subscriber 2: writes the audit trail. */
    public static final String STATUS_AUDIT_QUEUE = "application.status.audit";
}
