package com.uep.sors.controller;

import com.uep.sors.messaging.DeadLetterStore;
import com.uep.sors.messaging.MessagingTopology;
import com.uep.sors.repository.OrganizationRepository;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/** Monitoring: reports the status of the database, Redis and RabbitMQ (and the DLQ size). */
@RestController
public class HealthController {

    private final OrganizationRepository organizationRepository;
    private final ObjectProvider<StringRedisTemplate> redis;
    private final ObjectProvider<RabbitTemplate> rabbit;
    private final DeadLetterStore deadLetterStore;
    private final boolean redisEnabled;
    private final boolean rabbitEnabled;

    public HealthController(OrganizationRepository organizationRepository, ObjectProvider<StringRedisTemplate> redis,
                            ObjectProvider<RabbitTemplate> rabbit, DeadLetterStore deadLetterStore,
                            @Value("${REDIS_URL:}") String redisUrl, @Value("${RABBITMQ_URL:}") String rabbitUrl) {
        this.organizationRepository = organizationRepository;
        this.redis = redis;
        this.rabbit = rabbit;
        this.deadLetterStore = deadLetterStore;
        this.redisEnabled = !redisUrl.isBlank();
        this.rabbitEnabled = !rabbitUrl.isBlank();
    }

    @GetMapping("/api/health")
    public Map<String, Object> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "ok");
        body.put("timestamp", Instant.now().toString());

        try {
            body.put("database", Map.of("status", "UP", "organizations", organizationRepository.count()));
        } catch (Exception e) {
            body.put("database", Map.of("status", "DOWN"));
            body.put("status", "degraded");
        }

        if (!redisEnabled) {
            body.put("redis", Map.of("status", "NOT_CONFIGURED", "fallback", "in-memory cache"));
        } else {
            try {
                String pong = redis.getObject().execute(
                        (org.springframework.data.redis.core.RedisCallback<String>) connection -> connection.ping());
                body.put("redis", Map.of("status", "UP", "ping", String.valueOf(pong)));
            } catch (Exception e) {
                body.put("redis", Map.of("status", "DOWN", "fallback", "database reads"));
                body.put("status", "degraded");
            }
        }

        if (!rabbitEnabled) {
            body.put("rabbitmq", Map.of("status", "NOT_CONFIGURED", "fallback", "direct delivery",
                    "deadLetters", deadLetterStore.size()));
        } else {
            try {
                RabbitAdmin admin = new RabbitAdmin(rabbit.getObject());
                Properties dlq = admin.getQueueProperties(MessagingTopology.EMAIL_DLQ);
                Properties queue = admin.getQueueProperties(MessagingTopology.EMAIL_QUEUE);
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("status", "UP");
                r.put("emailQueueMessages", queue == null ? 0 : queue.get(RabbitAdmin.QUEUE_MESSAGE_COUNT));
                r.put("deadLetterQueueMessages", dlq == null ? 0 : dlq.get(RabbitAdmin.QUEUE_MESSAGE_COUNT));
                body.put("rabbitmq", r);
            } catch (Exception e) {
                body.put("rabbitmq", Map.of("status", "DOWN", "fallback", "direct delivery"));
                body.put("status", "degraded");
            }
        }
        return body;
    }
}
