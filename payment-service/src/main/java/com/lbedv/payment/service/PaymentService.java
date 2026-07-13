package com.lbedv.payment.service;

import com.lbedv.payment.dto.PaymentNotificationRequest;
import com.lbedv.payment.dto.PaymentRequest;
import com.lbedv.payment.kafka.NotificationProducer;
import com.lbedv.payment.mapper.PaymentMapper;
import com.lbedv.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final NotificationProducer notificationProducer;

    @Transactional
    public Long createPayment(PaymentRequest request) {
        log.info("Processing payment creation for amount {} and method {}", request.amount(), request.paymentMethod());
        var payment = paymentRepository.save(paymentMapper.toPayment(request));

        notificationProducer.sendNotification(
                new PaymentNotificationRequest(
                        request.orderReference(),
                        request.amount(),
                        request.paymentMethod(),
                        request.customer().firstName(),
                        request.customer().lastName(),
                        request.customer().email()
                )
        );

        log.info("Payment created successfully with ID: {}", payment.getId());
        return payment.getId();
    }
}
