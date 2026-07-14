package com.lbedv.notification.dto.order;

import com.lbedv.notification.dto.payment.PaymentMethod;

import java.math.BigDecimal;
import java.util.List;

public record OrderConfirmation(
        String orderReference,
        BigDecimal orderAmount,
        PaymentMethod paymentMethod,
        Customer customer,
        List<Product> products) {
}
