package com.lbedv.order.service;

import com.lbedv.order.client.CustomerClient;
import com.lbedv.order.client.ProductClient;
import com.lbedv.order.common.exception.BusinessException;
import com.lbedv.order.dto.OrderConfirmation;
import com.lbedv.order.dto.OrderRequest;
import com.lbedv.order.dto.OrderResponse;
import com.lbedv.order.model.OrderStatus;
import com.lbedv.order.mapper.OrderMapper;
import com.lbedv.order.repository.OrderRepository;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final CustomerClient customerClient;
    private final ProductClient productClient;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Long createOrder(OrderRequest request) {
        log.info("Creating order with reference: {}", request.reference());
        var customer = customerClient.findCustomerById(request.customerId())
                .orElseThrow(() -> new BusinessException("Cannot create order:: No customer exists with the provided ID" + request.customerId()));

        var purchasedProducts = productClient.purchaseProducts(request.products());

        var order = orderRepository.save(orderMapper.toOrder(request));

        eventPublisher.publishEvent(
                new OrderConfirmation(
                        order.getId(),
                        request.reference(),
                        request.amount(),
                        request.paymentMethod(),
                        customer,
                        purchasedProducts
                )
        );
        return order.getId();
    }

    public List<OrderResponse> findAllOrders() {
        log.info("Fetching all orders");
        return orderRepository.findAll()
                .stream()
                .map(orderMapper::toOrderResponse)
                .collect(Collectors.toList());
    }

    public OrderResponse findOrderById(Long orderId) {
        log.info("Fetching order with ID: {}", orderId);
        return orderRepository.findById(orderId)
                .map(orderMapper::toOrderResponse)
                .orElseThrow(() -> new EntityNotFoundException(String.format("No order found with the provided ID: %d", orderId)));
    }

    @Transactional
    public void updateOrderStatus(String reference, OrderStatus status) {
        var order = orderRepository.findByReference(reference)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with reference: " + reference));
        order.setStatus(status);
        orderRepository.save(order);
        log.info("Order {} status updated to {}", reference, status);
    }
}