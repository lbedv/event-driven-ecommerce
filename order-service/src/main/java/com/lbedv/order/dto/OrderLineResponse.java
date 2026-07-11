package com.lbedv.order.dto;

public record OrderLineResponse(
        Long id,
        Long productId,
        double quantity
) {
}