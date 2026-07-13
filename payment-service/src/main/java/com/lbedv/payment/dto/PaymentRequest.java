package com.lbedv.payment.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.lbedv.payment.model.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

import static com.fasterxml.jackson.annotation.JsonInclude.*;

@JsonInclude(Include.NON_EMPTY)
public record PaymentRequest(

        @NotNull(message = "Payment amount is required")
        @Positive(message = "Payment amount should be greater than zero")
        BigDecimal amount,

        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod,

        @NotNull(message = "Order ID is required")
        Long orderId,

        @NotBlank(message = "Order reference is required")
        String orderReference,

        @NotNull(message = "Customer is required")
        @Valid
        Customer customer
) {
}
