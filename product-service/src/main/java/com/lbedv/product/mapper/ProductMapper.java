package com.lbedv.product.mapper;

import com.lbedv.product.dto.ProductPurchaseResponse;
import com.lbedv.product.dto.ProductRequest;
import com.lbedv.product.dto.ProductResponse;
import com.lbedv.product.model.Category;
import com.lbedv.product.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toProduct(ProductRequest request, Category category) {
        return Product.builder()
                .id(null)
                .name(request.name())
                .description(request.description())
                .availableQuantity(request.availableQuantity())
                .price(request.price())
                .category(category)
                .build();
    }

    public ProductResponse toProductResponse(Product product) {
        Category category = product.getCategory();

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getAvailableQuantity(),
                product.getPrice(),
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }

    public ProductPurchaseResponse toProductPurchaseResponse(Product product, Integer quantity) {
        return new ProductPurchaseResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                quantity
        );
    }
}