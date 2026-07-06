package com.lbedv.product.controller;

import com.lbedv.product.dto.ProductPurchaseRequest;
import com.lbedv.product.dto.ProductPurchaseResponse;
import com.lbedv.product.dto.ProductRequest;
import com.lbedv.product.dto.ProductResponse;
import com.lbedv.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Product Service API", description = "Product management API")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @Operation(summary = "Create a new product", description = "Create a new product with the provided details")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Product created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid product request payload"),
            @ApiResponse(responseCode = "404", description = "Category not found")
    })
    public ResponseEntity<Long> createProduct(
            @RequestBody @Valid ProductRequest request
    ) {
        log.info("Received request to create product: {}", request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(request));
    }

    @PostMapping("/purchase")
    @Operation(summary = "Purchase products", description = "Purchase products with the provided details")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products purchased successfully"),
            @ApiResponse(responseCode = "400", description = "Not enough quantity or invalid product request")
    })
    public ResponseEntity<List<ProductPurchaseResponse>> purchaseProducts(
            @RequestBody @NotEmpty List<@Valid ProductPurchaseRequest> request
    ) {
        log.info("Received request to purchase {} products", request.size());
        return ResponseEntity.ok(productService.purchaseProducts(request));
    }

    @GetMapping("/{product-id}")
    @Operation(summary = "Find product by ID", description = "Find a product by the provided ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponse> findProductById(
            @PathVariable("product-id") Long productId
    ) {
        log.info("Received request to find product by ID: {}", productId);
        return ResponseEntity.ok(productService.findProductById(productId));
    }

    @GetMapping
    @Operation(summary = "Get all products", description = "Retrieves the list of all products")
    @ApiResponse(responseCode = "200", description = "List of products retrieved successfully")
    public ResponseEntity<List<ProductResponse>> findAllProducts() {
        log.info("Received request to fetch all products");
        return ResponseEntity.ok(productService.findAllProducts());
    }
}