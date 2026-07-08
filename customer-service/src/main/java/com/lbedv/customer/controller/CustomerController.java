package com.lbedv.customer.controller;

import com.lbedv.customer.dto.CustomerRequest;
import com.lbedv.customer.dto.CustomerResponse;
import com.lbedv.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Customer Management", description = "Endpoints for managing customers")
public class CustomerController {

    private final CustomerService service;

    @PostMapping
    @Operation(summary = "Create a new customer", description = "Creates a new customer and returns its ID")
    @ApiResponse(responseCode = "201", description = "Customer successfully created")
    @ApiResponse(responseCode = "400", description = "Invalid request payload")
    public ResponseEntity<String> createCustomer(
            @RequestHeader(value = "X-User-Id", required = true) String userId,
            @RequestBody @Valid CustomerRequest request
    ) {
        log.info("Received request to create customer: {} for user: {}", request.email(), userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createCustomer(userId, request));
    }

    @PutMapping("/{customer-id}")
    @Operation(summary = "Update an existing customer", description = "Updates customer details based on ID")
    @ApiResponse(responseCode = "202", description = "Customer successfully updated")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    @ApiResponse(responseCode = "400", description = "Invalid request payload")
    public ResponseEntity<Void> updateCustomer(
            @PathVariable("customer-id") String customerId,
            @RequestBody @Valid CustomerRequest request
    ) {
        log.info("Received request to update customer with ID: {}", customerId);
        service.updateCustomer(customerId, request);
        return ResponseEntity.accepted().build();
    }

    @GetMapping
    @Operation(summary = "Get all customers", description = "Retrieves a list of all customers")
    @ApiResponse(responseCode = "200", description = "List of customers retrieved")
    public ResponseEntity<List<CustomerResponse>> findAll() {
        log.info("Received request to fetch all customers");
        return ResponseEntity.ok(service.findAllCustomers());
    }

    @GetMapping("/exists/{customer-id}")
    @Operation(summary = "Check if customer exists", description = "Returns true if customer with the given ID exists")
    @ApiResponse(responseCode = "200", description = "Existence check completed")
    public ResponseEntity<Boolean> existsById(
            @PathVariable("customer-id") String customerId
    ) {
        log.info("Received request to check if customer exists with ID: {}", customerId);
        return ResponseEntity.ok(service.existsById(customerId));
    }

    @GetMapping("/{customer-id}")
    @Operation(summary = "Get customer by ID", description = "Retrieves a specific customer by ID")
    @ApiResponse(responseCode = "200", description = "Customer retrieved")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    public ResponseEntity<CustomerResponse> findById(
            @PathVariable("customer-id") String customerId
    ) {
        log.info("Received request to find customer by ID: {}", customerId);
        return ResponseEntity.ok(service.findById(customerId));
    }

    @DeleteMapping("/{customer-id}")
    @Operation(summary = "Delete customer by ID", description = "Deletes a customer if it exists")
    @ApiResponse(responseCode = "202", description = "Customer successfully deleted")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    public ResponseEntity<Void> delete(
            @PathVariable("customer-id") String customerId
    ) {
        log.info("Received request to delete customer with ID: {}", customerId);
        service.deleteCustomer(customerId);
        return ResponseEntity.accepted().build();
    }
}
