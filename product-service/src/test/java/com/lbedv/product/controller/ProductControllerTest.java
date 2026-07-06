package com.lbedv.product.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lbedv.product.dto.ProductPurchaseRequest;
import com.lbedv.product.dto.ProductPurchaseResponse;
import com.lbedv.product.dto.ProductRequest;
import com.lbedv.product.dto.ProductResponse;
import com.lbedv.product.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService productService;

    @Test
    void shouldCreateProduct() throws Exception {
        ProductRequest request = new ProductRequest("Laptop", "Gaming", 10, BigDecimal.TEN, 1L);
        when(productService.createProduct(any(ProductRequest.class))).thenReturn(100L);

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().string("100"));
                
        verify(productService).createProduct(any(ProductRequest.class));
    }

    @Test
    void shouldPurchaseProducts() throws Exception {
        List<ProductPurchaseRequest> request = List.of(new ProductPurchaseRequest(1L, 2));
        List<ProductPurchaseResponse> response = List.of(new ProductPurchaseResponse(1L, "Laptop", "Gaming", BigDecimal.TEN, 2));
        
        when(productService.purchaseProducts(anyList())).thenReturn(response);

        mockMvc.perform(post("/api/v1/products/purchase")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].name").value("Laptop"));
                
        verify(productService).purchaseProducts(anyList());
    }

    @Test
    void shouldFindProductById() throws Exception {
        ProductResponse response = new ProductResponse(1L, "Laptop", "Gaming", 10, BigDecimal.TEN, 1L, "Electronics", "Devices");
        when(productService.findProductById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/products/1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Laptop"));
                
        verify(productService).findProductById(1L);
    }

    @Test
    void shouldFindAllProducts() throws Exception {
        ProductResponse response = new ProductResponse(1L, "Laptop", "Gaming", 10, BigDecimal.TEN, 1L, "Electronics", "Devices");
        when(productService.findAllProducts()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/products")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Laptop"));
                
        verify(productService).findAllProducts();
    }
}
