package com.lbedv.order.dto;

import com.lbedv.order.model.PaymentMethod;




import java.math.BigDecimal;
import java.util.List;

public record OrderConfirmation(
        Long orderId,
        String orderReference,
        BigDecimal orderAmount,
        PaymentMethod paymentMethod,
        CustomerResponse customer,
        List<PurchaseResponse> products
) {
}