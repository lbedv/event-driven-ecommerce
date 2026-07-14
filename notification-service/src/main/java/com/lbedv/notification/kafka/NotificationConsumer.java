package com.lbedv.notification.kafka;

import com.lbedv.notification.dto.order.OrderConfirmation;
import com.lbedv.notification.dto.payment.PaymentConfirmation;
import com.lbedv.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import static java.lang.String.format;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "${spring.kafka.topic.payment}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumePaymentSuccessNotification(PaymentConfirmation paymentConfirmation) {
        log.info(format("Consuming message from payment-topic Topic:: %s", paymentConfirmation));
        notificationService.savePaymentConfirmation(paymentConfirmation);
    }

    @KafkaListener(topics = "${spring.kafka.topic.order}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeOrderConfirmationNotification(OrderConfirmation orderConfirmation) {
        log.info(format("Consuming message from order-topic Topic:: %s", orderConfirmation));
        notificationService.saveOrderConfirmation(orderConfirmation);
    }
    
}
