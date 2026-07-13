package com.lbedv.payment.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.lbedv.payment.model.PaymentMethod;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderConfirmation(
        Long orderId,
        String orderReference,
        BigDecimal orderAmount,
        PaymentMethod paymentMethod,
        Customer customer
) {
}
