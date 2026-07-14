package com.lbedv.notification.service;

import com.lbedv.notification.dto.order.OrderConfirmation;
import com.lbedv.notification.dto.payment.PaymentConfirmation;

public interface NotificationService {
    void savePaymentConfirmation(PaymentConfirmation paymentConfirmation);
    void saveOrderConfirmation(OrderConfirmation orderConfirmation);
}
