package com.lbedv.notification.service;

import com.lbedv.notification.dto.order.OrderConfirmation;
import com.lbedv.notification.dto.payment.PaymentConfirmation;
import jakarta.mail.MessagingException;

public interface EmailService {
    void sendPaymentSuccessEmail(PaymentConfirmation paymentConfirmation) throws MessagingException;
    void sendOrderConfirmationEmail(OrderConfirmation orderConfirmation) throws MessagingException;
}
