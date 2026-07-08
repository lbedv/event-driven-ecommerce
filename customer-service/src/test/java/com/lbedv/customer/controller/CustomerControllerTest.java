package com.lbedv.customer.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lbedv.customer.dto.CustomerRequest;
import com.lbedv.customer.dto.CustomerResponse;
import com.lbedv.customer.model.Address;
import com.lbedv.customer.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CustomerService customerService;

    @Test
    void shouldCreateCustomer() throws Exception {
        CustomerRequest request = new CustomerRequest("John", "Doe", "john@example.com", new Address("St", "1", "123", "City", "Country"));
        when(customerService.createCustomer(any(String.class), any(CustomerRequest.class))).thenReturn("123");

        mockMvc.perform(post("/api/v1/customers")
                .header("X-User-Id", "123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().string("123"));
                
        verify(customerService).createCustomer(any(String.class), any(CustomerRequest.class));
    }

    @Test
    void shouldFindAllCustomers() throws Exception {
        CustomerResponse response = new CustomerResponse("123", "John", "Doe", "john@example.com", null);
        when(customerService.findAllCustomers()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/customers")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("123"))
                .andExpect(jsonPath("$[0].firstName").value("John"));
                
        verify(customerService).findAllCustomers();
    }

    @Test
    void shouldFindCustomerById() throws Exception {
        CustomerResponse response = new CustomerResponse("123", "John", "Doe", "john@example.com", null);
        when(customerService.findById("123")).thenReturn(response);

        mockMvc.perform(get("/api/v1/customers/123")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("123"))
                .andExpect(jsonPath("$.firstName").value("John"));
                
        verify(customerService).findById("123");
    }

    @Test
    void shouldDeleteCustomer() throws Exception {
        mockMvc.perform(delete("/api/v1/customers/123"))
                .andExpect(status().isAccepted());
                
        verify(customerService).deleteCustomer("123");
    }
}
