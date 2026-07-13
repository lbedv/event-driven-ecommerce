package com.lbedv.payment.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.lbedv.payment.model.PaymentMethod;

import java.math.BigDecimal;

import static com.fasterxml.jackson.annotation.JsonInclude.*;

@JsonInclude(Include.NON_EMPTY)
public record PaymentNotificationRequest(
        String orderReference,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        String customerFirstname,
        String customerLastname,
        String customerEmail
) {
}
