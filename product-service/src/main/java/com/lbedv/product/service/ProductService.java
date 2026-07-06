package com.lbedv.product.service;

import com.lbedv.product.common.exception.ProductPurchaseException;
import com.lbedv.product.dto.*;
import com.lbedv.product.mapper.ProductMapper;
import com.lbedv.product.model.Category;
import com.lbedv.product.model.Product;
import com.lbedv.product.repository.CategoryRepository;
import com.lbedv.product.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Transactional
    public Long createProduct(ProductRequest request) {
        log.info("Creating product with name: {}", request.name());
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new EntityNotFoundException("Category not found with ID: " + request.categoryId()));
        var product = productMapper.toProduct(request, category);
        return productRepository.save(product).getId();
    }

    @Transactional(rollbackFor = ProductPurchaseException.class)
    public List<ProductPurchaseResponse> purchaseProducts(List<ProductPurchaseRequest> request) {
        log.info("Purchasing products: {} requested items", request.size());
        var requestedQuantities = request.stream()
                .collect(Collectors.toMap(
                        ProductPurchaseRequest::productId,
                        ProductPurchaseRequest::quantity,
                        Integer::sum
                ));

        var productIds = requestedQuantities.keySet().stream()
                .sorted()
                .toList();

        var storedProductsMap = productRepository.findAllByIdInOrderById(productIds)
                .stream()
                .collect(Collectors.toMap(Product::getId, product -> product));

        if (productIds.size() != storedProductsMap.size()) {
            throw new ProductPurchaseException("One or more products does not exist");
        }

        for (var entry : requestedQuantities.entrySet()) {
            var product = storedProductsMap.get(entry.getKey());
            int currentStock = product.getAvailableQuantity() != null ? product.getAvailableQuantity() : 0;
            if (currentStock < entry.getValue()) {
                throw new ProductPurchaseException(
                        "Not enough quantity available for product ID: " + entry.getKey()
                );
            }
        }

        var purchasedProducts = new ArrayList<ProductPurchaseResponse>();
        for (var productRequest : request) {
            var product = storedProductsMap.get(productRequest.productId());
            int currentStock = product.getAvailableQuantity() != null ? product.getAvailableQuantity() : 0;
            int newAvailableQuantity = currentStock - productRequest.quantity();
            product.setAvailableQuantity(newAvailableQuantity);

            purchasedProducts.add(
                    productMapper.toProductPurchaseResponse(product, productRequest.quantity())
            );
        }

        return purchasedProducts;
    }

    public ProductResponse findProductById(Long productId) {
        log.info("Fetching product with ID: {}", productId);
        return productRepository.findById(productId)
                .map(productMapper::toProductResponse)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with ID: " + productId));
    }

    public List<ProductResponse> findAllProducts() {
        log.info("Fetching all products");
        return productRepository.findAll()
                .stream()
                .map(productMapper::toProductResponse)
                .toList();
    }
}