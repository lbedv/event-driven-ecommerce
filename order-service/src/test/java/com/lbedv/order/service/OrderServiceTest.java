package com.lbedv.order.service;

import com.lbedv.order.client.CustomerClient;
import com.lbedv.order.client.ProductClient;
import com.lbedv.order.common.exception.BusinessException;
import com.lbedv.order.dto.*;
import com.lbedv.order.mapper.OrderMapper;
import com.lbedv.order.model.Order;
import com.lbedv.order.model.OrderStatus;
import com.lbedv.order.model.PaymentMethod;
import com.lbedv.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderMapper orderMapper;
    @Mock
    private CustomerClient customerClient;
    @Mock
    private ProductClient productClient;
    @Mock
    private org.springframework.context.ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private OrderService orderService;

    private OrderRequest request;
    private CustomerResponse customer;

    @BeforeEach
    void setUp() {
        request = new OrderRequest(
                "ORD-123",
                new BigDecimal("100.00"),
                PaymentMethod.CREDIT_CARD,
                "customer-1",
                List.of(new PurchaseRequest(1L, 2.0))
        );

        customer = new CustomerResponse(
                "customer-1",
                "John",
                "Doe",
                "john@example.com"
        );
    }

    @Test
    void shouldCreateOrderSuccessfully() {
        // Given
        Order order = new Order();
        order.setId(10L);
        order.setReference("REF-123");

        when(customerClient.findCustomerById("customer-1")).thenReturn(Optional.of(customer));
        when(productClient.purchaseProducts(any())).thenReturn(List.of(
                new PurchaseResponse(1L, "Product 1", "Desc", new BigDecimal("50.0"), 2.0)
        ));
        when(orderMapper.toOrder(request)).thenReturn(order);
        when(orderRepository.save(order)).thenReturn(order);

        // When
        Long orderId = orderService.createOrder(request);

        // Then
        assertEquals(10L, orderId);
        verify(customerClient, times(1)).findCustomerById("customer-1");
        verify(productClient, times(1)).purchaseProducts(request.products());
        verify(orderRepository, times(1)).save(order);
        verify(eventPublisher, times(1)).publishEvent(any(OrderConfirmation.class));
    }

    @Test
    void shouldThrowExceptionWhenCustomerNotFound() {
        // Given
        when(customerClient.findCustomerById("customer-1")).thenReturn(Optional.empty());

        // When/Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            orderService.createOrder(request);
        });

        assertTrue(exception.getMsg().contains("No customer exists"));
        verify(productClient, never()).purchaseProducts(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldFindAllOrders() {
        // Given
        Order order = new Order();
        order.setId(1L);
        when(orderRepository.findAll()).thenReturn(List.of(order));
        when(orderMapper.toOrderResponse(order)).thenReturn(new OrderResponse(1L, "REF", BigDecimal.TEN, PaymentMethod.VISA, OrderStatus.PENDING, "c1", List.of()));

        // When
        List<OrderResponse> responses = orderService.findAllOrders();

        // Then
        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).id());
        verify(orderRepository, times(1)).findAll();
    }
}
