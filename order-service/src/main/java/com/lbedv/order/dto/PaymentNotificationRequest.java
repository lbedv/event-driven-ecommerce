package com.lbedv.order.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentNotificationRequest(
        String orderReference
) {}
