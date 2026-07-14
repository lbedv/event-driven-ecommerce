package com.lbedv.notification.service.impl;

import com.lbedv.notification.dto.order.Customer;
import com.lbedv.notification.dto.order.OrderConfirmation;
import com.lbedv.notification.dto.payment.PaymentConfirmation;
import com.lbedv.notification.dto.payment.PaymentMethod;
import com.lbedv.notification.model.Notification;
import com.lbedv.notification.model.NotificationType;
import com.lbedv.notification.repository.NotificationRepository;
import com.lbedv.notification.service.EmailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    @Test
    void processPaymentConfirmation_shouldSaveNotificationAndSendEmail() {
        PaymentConfirmation confirmation = new PaymentConfirmation(
                "REF-123",
                BigDecimal.valueOf(100),
                PaymentMethod.CREDIT_CARD,
                "John",
                "Doe",
                "test@example.com"
        );

        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.savePaymentConfirmation(confirmation);

        ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(notificationCaptor.capture());
        Notification savedNotification = notificationCaptor.getValue();

        assertEquals(NotificationType.PAYMENT_CONFIRMATION, savedNotification.getType());
        assertNotNull(savedNotification.getNotificationDate());
        assertEquals("test@example.com", savedNotification.getPaymentConfirmation().customerEmail());

        try {
            verify(emailService).sendPaymentSuccessEmail(confirmation);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void saveOrderConfirmation_shouldSaveNotificationAndSendEmail() {
        OrderConfirmation confirmation = new OrderConfirmation(
                "ORD-456",
                BigDecimal.valueOf(250),
                PaymentMethod.CREDIT_CARD,
                new Customer("CUST-1", "Jane", "Smith", "jane.smith@example.com"),
                Collections.emptyList()
        );

        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.saveOrderConfirmation(confirmation);

        ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(notificationCaptor.capture());
        Notification savedNotification = notificationCaptor.getValue();

        assertEquals(NotificationType.ORDER_CONFIRMATION, savedNotification.getType());
        assertNotNull(savedNotification.getNotificationDate());
        assertEquals("jane.smith@example.com", savedNotification.getOrderConfirmation().customer().email());

        try {
            verify(emailService).sendOrderConfirmationEmail(confirmation);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
