package com.lbedv.notification.kafka;

import com.lbedv.notification.dto.payment.PaymentConfirmation;
import com.lbedv.notification.dto.payment.PaymentMethod;
import com.lbedv.notification.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration;
import org.springframework.boot.autoconfigure.data.mongo.MongoRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@SpringBootTest
@DirtiesContext
@EmbeddedKafka(partitions = 1, brokerProperties = { "listeners=PLAINTEXT://localhost:9092", "port=9092" }, topics = {"payment-topic", "order-topic"})
@EnableAutoConfiguration(exclude = {MongoAutoConfiguration.class, MongoDataAutoConfiguration.class, MongoRepositoriesAutoConfiguration.class})
class NotificationConsumerIntegrationTest {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @MockitoBean
    private NotificationService notificationService;

    @MockitoBean
    private JavaMailSender javaMailSender;

    @Test
    void shouldConsumePaymentConfirmationAndInvokeService() throws Exception {
        PaymentConfirmation paymentConfirmation = new PaymentConfirmation(
                "REF-12345",
                BigDecimal.valueOf(100),
                PaymentMethod.CREDIT_CARD,
                "Integration",
                "Test",
                "test@example.com"
        );

        // Send message to embedded kafka
        kafkaTemplate.send("payment-topic", paymentConfirmation);

        // Verify that the consumer processed it and called the service
        verify(notificationService, timeout(10000).times(1)).savePaymentConfirmation(any(PaymentConfirmation.class));
    }
}
