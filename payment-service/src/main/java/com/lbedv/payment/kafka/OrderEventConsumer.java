package com.lbedv.payment.kafka;

import com.lbedv.payment.dto.OrderConfirmation;
import com.lbedv.payment.dto.PaymentRequest;
import com.lbedv.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final PaymentService paymentService;

    @KafkaListener(topics = "order-topic", groupId = "paymentGroup")
    public void consumeOrderConfirmation(OrderConfirmation orderConfirmation) {
        log.info("Received order event to process payment for order: {}", orderConfirmation.orderReference());
        
        var paymentRequest = new PaymentRequest(
                orderConfirmation.orderAmount(),
                orderConfirmation.paymentMethod(),
                orderConfirmation.orderId(),
                orderConfirmation.orderReference(),
                orderConfirmation.customer()
        );
        
        paymentService.createPayment(paymentRequest);
    }
}
