package com.lbedv.order.controller;

import com.lbedv.order.dto.OrderRequest;
import com.lbedv.order.dto.OrderResponse;
import com.lbedv.order.service.OrderService;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Order Service API", description = "Order management API")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Create a new order", description = "Create a new order with the provided details")
    @ApiResponse(responseCode = "200", description = "Order created successfully")
    public ResponseEntity<Long> createOrder(
            @RequestBody @Valid OrderRequest request
    ) {
        log.info("Received request to create order: {}", request.reference());
        return ResponseEntity.ok(orderService.createOrder(request));
    }

    @GetMapping
    @Operation(summary = "Get all orders", description = "Retrieves the list of all orders")
    @ApiResponse(responseCode = "200", description = "List of orders retrieved successfully")
    public ResponseEntity<List<OrderResponse>> findAllOrders() {
        log.info("Received request to fetch all orders");
        return ResponseEntity.ok(orderService.findAllOrders());
    }

    @GetMapping("/{order-id}")
    @Operation(summary = "Find order by ID", description = "Find an order by the provided ID")
    @ApiResponse(responseCode = "200", description = "Order retrieved successfully")
    public ResponseEntity<OrderResponse> findOrderById(
            @PathVariable("order-id") Long orderId
    ) {
        log.info("Received request to find order by ID: {}", orderId);
        return ResponseEntity.ok(orderService.findOrderById(orderId));
    }
}