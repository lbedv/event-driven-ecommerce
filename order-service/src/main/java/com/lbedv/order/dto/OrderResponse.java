package com.lbedv.order.dto;

import com.lbedv.order.model.OrderStatus;
import com.lbedv.order.model.PaymentMethod;


import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

import static com.fasterxml.jackson.annotation.JsonInclude.*;

import java.util.List;

@JsonInclude(Include.NON_EMPTY)
public record OrderResponse(
        Long id,
        String reference,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        OrderStatus status,
        String customerId,
        List<OrderLineResponse> lines
) {
}