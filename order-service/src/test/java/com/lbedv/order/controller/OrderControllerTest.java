package com.lbedv.order.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lbedv.order.dto.OrderRequest;
import com.lbedv.order.model.PaymentMethod;
import com.lbedv.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;

import java.math.BigDecimal;
import java.util.List;
import com.lbedv.order.dto.PurchaseRequest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @MockitoBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OrderService orderService;

    @Test
    void shouldCreateOrderAndReturnId() throws Exception {
        OrderRequest request = new OrderRequest(
                "ORD-123",
                BigDecimal.valueOf(100),
                PaymentMethod.CREDIT_CARD,
                "customer-1",
                List.of(new PurchaseRequest(1L, 2.0))
        );

        when(orderService.createOrder(any(OrderRequest.class))).thenReturn(1L);

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(1L));
    }
}
