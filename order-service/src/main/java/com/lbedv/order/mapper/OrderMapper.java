package com.lbedv.order.mapper;

import com.lbedv.order.dto.OrderLineResponse;
import com.lbedv.order.dto.OrderRequest;
import com.lbedv.order.dto.OrderResponse;
import com.lbedv.order.dto.PurchaseRequest;
import com.lbedv.order.model.Order;
import com.lbedv.order.model.OrderLine;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {
    public Order toOrder(OrderRequest request) {
        if (request == null) {
            return null;
        }
        Order order = Order.builder()
                .id(null)
                .reference(request.reference())
                .totalAmount(request.amount())
                .paymentMethod(request.paymentMethod())
                .customerId(request.customerId())
                .build();
                
        if (request.products() != null) {
            for (PurchaseRequest product : request.products()) {
                OrderLine line = OrderLine.builder()
                        .productId(product.productId())
                        .quantity(product.quantity())
                        .build();
                order.addOrderLine(line);
            }
        }
        return order;
    }

    public OrderResponse toOrderResponse(Order order) {
        List<OrderLineResponse> lines = order.getOrderLines() != null 
            ? order.getOrderLines().stream()
                .map(line -> new OrderLineResponse(line.getId(), line.getProductId(), line.getQuantity()))
                .collect(Collectors.toList())
            : List.of();

        return new OrderResponse(
                order.getId(),
                order.getReference(),
                order.getTotalAmount(),
                order.getPaymentMethod(),
                order.getStatus(),
                order.getCustomerId(),
                lines
        );
    }
}