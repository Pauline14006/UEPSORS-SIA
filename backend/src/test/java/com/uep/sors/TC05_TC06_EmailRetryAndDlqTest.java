package com.uep.sors;

import com.uep.sors.messaging.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Queue;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * TC-05 (Mock API): the Brevo email API is mocked to fail, then succeed; the worker retries.
 * TC-06 (Error handling): a message that fails 3 times is dead-lettered, and the RabbitMQ
 * email queue is declared with the dead letter exchange that routes to the DLQ.
 */
class TC05_TC06_EmailRetryAndDlqTest {

    private BrevoEmailClient brevo;
    private DeadLetterStore deadLetters;
    private EmailWorker worker;
    private final EmailMessage message = new EmailMessage("juan@example.com", "Subject", "<p>Hi</p>", "OTP_LOGIN");

    @BeforeEach
    void setUp() {
        brevo = mock(BrevoEmailClient.class);
        deadLetters = new DeadLetterStore();
        worker = new EmailWorker(brevo, deadLetters);
        ReflectionTestUtils.setField(worker, "retryDelayMs", 0L);
    }

    @Test
    @DisplayName("TC-05 Mocked Brevo failure is retried and the email is then delivered")
    void mockedFailureIsRetried() {
        doThrow(new RuntimeException("Brevo 503 Service Unavailable"))
                .doNothing()
                .when(brevo).send(any());

        boolean delivered = worker.deliverWithRetry(message);

        assertThat(delivered).isTrue();
        verify(brevo, times(2)).send(message);
        assertThat(deadLetters.size()).isZero();
    }

    @Test
    @DisplayName("TC-06 Message failing 3 times goes to the dead letter queue")
    void failingMessageIsDeadLettered() {
        doThrow(new RuntimeException("Brevo 503 Service Unavailable")).when(brevo).send(any());

        boolean delivered = worker.deliverWithRetry(message);

        assertThat(delivered).isFalse();
        verify(brevo, times(EmailWorker.MAX_ATTEMPTS)).send(message);
        assertThat(deadLetters.list()).singleElement()
                .satisfies(d -> assertThat(d.recipient()).isEqualTo("juan@example.com"));
    }

    @Test
    @DisplayName("TC-06 RabbitMQ email queue routes rejected messages to the DLQ")
    void rabbitQueueHasDeadLetterRouting() {
        Queue q = new RabbitConfig().emailQueue();
        assertThat(q.getName()).isEqualTo(MessagingTopology.EMAIL_QUEUE);
        assertThat(q.getArguments())
                .containsEntry("x-dead-letter-exchange", MessagingTopology.DEAD_LETTER_EXCHANGE)
                .containsEntry("x-dead-letter-routing-key", MessagingTopology.EMAIL_DLQ);
    }
}
