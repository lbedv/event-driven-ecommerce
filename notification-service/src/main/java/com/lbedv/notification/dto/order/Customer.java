package com.lbedv.notification.dto.order;

public record Customer(
        String id,
        String firstName,
        String lastName,
        String email
) {
}
