package com.lbedv.order.kafka;

import com.lbedv.order.dto.PaymentNotificationRequest;
import com.lbedv.order.model.OrderStatus;
import com.lbedv.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {

    private final OrderService orderService;

    @KafkaListener(topics = "payment-topic", groupId = "orderGroup")
    public void consumePaymentNotification(PaymentNotificationRequest request) {
        log.info("Received payment notification for order: {}", request.orderReference());
        orderService.updateOrderStatus(request.orderReference(), OrderStatus.PAID);
    }
}
