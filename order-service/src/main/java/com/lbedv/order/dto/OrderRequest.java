package com.lbedv.order.dto;

import com.lbedv.order.model.PaymentMethod;


import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

import static com.fasterxml.jackson.annotation.JsonInclude.*;

@JsonInclude(Include.NON_EMPTY)
public record OrderRequest(
        @NotBlank(message = "Order reference is required")
        String reference,

        @Positive(message = "Order amount should be greater than zero")
        @NotNull(message = "Order amount is required")
        BigDecimal amount,

        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod,

        @NotBlank(message = "Customer ID is required")
        String customerId,

        @NotEmpty(message = "Order should have at least one product")
        List<PurchaseRequest> products
) {
}