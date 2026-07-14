package com.lbedv.notification.service.impl;

import com.lbedv.notification.dto.order.OrderConfirmation;
import com.lbedv.notification.dto.payment.PaymentConfirmation;
import com.lbedv.notification.model.Notification;
import com.lbedv.notification.repository.NotificationRepository;
import com.lbedv.notification.service.EmailService;
import com.lbedv.notification.service.NotificationService;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static com.lbedv.notification.model.NotificationType.ORDER_CONFIRMATION;
import static com.lbedv.notification.model.NotificationType.PAYMENT_CONFIRMATION;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    @Override
    public void savePaymentConfirmation(PaymentConfirmation paymentConfirmation) {
        log.info("Saving payment confirmation to database for order: {}", paymentConfirmation.orderReference());
        notificationRepository.save(
                Notification.builder()
                        .type(PAYMENT_CONFIRMATION)
                        .notificationDate(LocalDateTime.now())
                        .paymentConfirmation(paymentConfirmation)
                        .build()
        );
        try {
            emailService.sendPaymentSuccessEmail(paymentConfirmation);
        } catch (MessagingException e) {
            log.error("Failed to send payment confirmation email", e);
        }
    }

    @Override
    public void saveOrderConfirmation(OrderConfirmation orderConfirmation) {
        log.info("Saving order confirmation to database for order: {}", orderConfirmation.orderReference());
        notificationRepository.save(
                Notification.builder()
                        .type(ORDER_CONFIRMATION)
                        .notificationDate(LocalDateTime.now())
                        .orderConfirmation(orderConfirmation)
                        .build()
        );
        try {
            emailService.sendOrderConfirmationEmail(orderConfirmation);
        } catch (MessagingException e) {
            log.error("Failed to send order confirmation email", e);
        }
    }
}
