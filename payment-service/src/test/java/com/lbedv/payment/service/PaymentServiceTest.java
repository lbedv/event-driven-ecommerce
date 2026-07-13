package com.lbedv.payment.service;

import com.lbedv.payment.dto.Customer;
import com.lbedv.payment.dto.PaymentNotificationRequest;
import com.lbedv.payment.dto.PaymentRequest;
import com.lbedv.payment.kafka.NotificationProducer;
import com.lbedv.payment.mapper.PaymentMapper;
import com.lbedv.payment.model.Payment;
import com.lbedv.payment.model.PaymentMethod;
import com.lbedv.payment.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentMapper paymentMapper;

    @Mock
    private NotificationProducer notificationProducer;

    @InjectMocks
    private PaymentService paymentService;

    private PaymentRequest paymentRequest;
    private Payment payment;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer("c1", "John", "Doe", "john.doe@example.com");
        paymentRequest = new PaymentRequest(
                BigDecimal.TEN,
                PaymentMethod.CREDIT_CARD,
                100L,
                "ORD-123",
                customer
        );

        payment = Payment.builder()
                .id(1L)
                .amount(BigDecimal.TEN)
                .paymentMethod(PaymentMethod.CREDIT_CARD)
                .orderId(100L)
                .build();
    }

    @Test
    void shouldCreatePaymentSuccessfully() {
        // Arrange
        when(paymentMapper.toPayment(paymentRequest)).thenReturn(payment);
        when(paymentRepository.save(payment)).thenReturn(payment);
        doNothing().when(notificationProducer).sendNotification(any(PaymentNotificationRequest.class));

        // Act
        Long paymentId = paymentService.createPayment(paymentRequest);

        // Assert
        assertEquals(1L, paymentId);
        
        verify(paymentMapper, times(1)).toPayment(paymentRequest);
        verify(paymentRepository, times(1)).save(payment);
        
        ArgumentCaptor<PaymentNotificationRequest> notificationCaptor = ArgumentCaptor.forClass(PaymentNotificationRequest.class);
        verify(notificationProducer, times(1)).sendNotification(notificationCaptor.capture());
        
        PaymentNotificationRequest capturedNotification = notificationCaptor.getValue();
        assertEquals("ORD-123", capturedNotification.orderReference());
        assertEquals(BigDecimal.TEN, capturedNotification.amount());
        assertEquals(PaymentMethod.CREDIT_CARD, capturedNotification.paymentMethod());
        assertEquals("John", capturedNotification.customerFirstname());
        assertEquals("Doe", capturedNotification.customerLastname());
        assertEquals("john.doe@example.com", capturedNotification.customerEmail());
    }
}
