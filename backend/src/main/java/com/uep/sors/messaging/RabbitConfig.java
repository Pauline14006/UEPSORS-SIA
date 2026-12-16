package com.uep.sors.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.net.ssl.SSLContext;
import java.net.URI;

/**
 * RabbitMQ topology. Active only when RABBITMQ_URL is set (for example a CloudAMQP amqps:// URL).
 *
 * notification.email ──(fails 3x)──▶ sors.dlx ──▶ notification.email.dlq
 * application.status.changed (fanout) ──▶ application.status.email
 *                                     └─▶ application.status.audit
 */
@Configuration
@ConditionalOnExpression("!'${RABBITMQ_URL:}'.isBlank()")
public class RabbitConfig {

    @Bean
    public ConnectionFactory rabbitConnectionFactory(@Value("${RABBITMQ_URL}") String url) throws Exception {
        String trimmed = url.trim();
        boolean tls = trimmed.regionMatches(true, 0, "amqps://", 0, 8);
        com.rabbitmq.client.ConnectionFactory rabbit = new com.rabbitmq.client.ConnectionFactory();
        // The client's own amqps handling trusts any certificate, so parse the URL as plain amqp
        // and add TLS with certificate and host name verification ourselves.
        rabbit.setUri(tls ? "amqp://" + trimmed.substring(8) : trimmed);
        if (tls) {
            if (URI.create(trimmed).getPort() < 0) rabbit.setPort(5671);
            rabbit.useSslProtocol(SSLContext.getDefault());
            rabbit.enableHostnameVerification();
        }
        CachingConnectionFactory factory = new CachingConnectionFactory(rabbit);
        factory.setConnectionTimeout(5000);
        return factory;
    }

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    // ─── Dead letter exchange + DLQ ───
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(MessagingTopology.DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    public Queue emailDeadLetterQueue() {
        return QueueBuilder.durable(MessagingTopology.EMAIL_DLQ).build();
    }

    @Bean
    public Binding emailDeadLetterBinding() {
        return BindingBuilder.bind(emailDeadLetterQueue()).to(deadLetterExchange()).with(MessagingTopology.EMAIL_DLQ);
    }

    // ─── Email queue (rejected messages are dead-lettered to the DLQ) ───
    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(MessagingTopology.EMAIL_QUEUE)
                .deadLetterExchange(MessagingTopology.DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(MessagingTopology.EMAIL_DLQ)
                .build();
    }

    // ─── Publish-Subscribe: fanout exchange with two subscriber queues ───
    @Bean
    public FanoutExchange statusExchange() {
        return new FanoutExchange(MessagingTopology.STATUS_EXCHANGE, true, false);
    }

    @Bean
    public Queue statusEmailQueue() {
        return QueueBuilder.durable(MessagingTopology.STATUS_EMAIL_QUEUE)
                .deadLetterExchange(MessagingTopology.DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(MessagingTopology.EMAIL_DLQ)
                .build();
    }

    @Bean
    public Queue statusAuditQueue() {
        return QueueBuilder.durable(MessagingTopology.STATUS_AUDIT_QUEUE)
                .deadLetterExchange(MessagingTopology.DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(MessagingTopology.EMAIL_DLQ)
                .build();
    }

    @Bean
    public Binding statusEmailBinding() {
        return BindingBuilder.bind(statusEmailQueue()).to(statusExchange());
    }

    @Bean
    public Binding statusAuditBinding() {
        return BindingBuilder.bind(statusAuditQueue()).to(statusExchange());
    }

    @Bean
    public RabbitListeners rabbitListeners(EmailWorker emailWorker, AuditLogger auditLogger,
                                           StatusEmailNotifier notifier, EventPublisher publisher) {
        return new RabbitListeners(emailWorker, auditLogger, notifier, publisher);
    }
}
