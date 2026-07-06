package com.lbedv.product.service;

import com.lbedv.product.common.exception.ProductPurchaseException;
import com.lbedv.product.dto.ProductPurchaseRequest;
import com.lbedv.product.dto.ProductPurchaseResponse;
import com.lbedv.product.dto.ProductRequest;
import com.lbedv.product.dto.ProductResponse;
import com.lbedv.product.mapper.ProductMapper;
import com.lbedv.product.model.Category;
import com.lbedv.product.model.Product;
import com.lbedv.product.repository.CategoryRepository;
import com.lbedv.product.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldCreateProductUsingCategoryFromRequest() {
        ProductRequest request = new ProductRequest(
                "Keyboard",
                "Mechanical keyboard",
                5,
                BigDecimal.valueOf(129.99),
                7L
        );
        Category category = Category.builder()
                .id(7L)
                .name("Accessories")
                .description("Peripheral devices")
                .build();
        Product product = Product.builder()
                .id(10L)
                .name("Keyboard")
                .description("Mechanical keyboard")
                .availableQuantity(5)
                .price(BigDecimal.valueOf(129.99))
                .category(category)
                .build();

        when(categoryRepository.findById(7L)).thenReturn(Optional.of(category));
        when(productMapper.toProduct(request, category)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(product);

        Long createdId = productService.createProduct(request);

        assertThat(createdId).isEqualTo(10L);
        verify(categoryRepository).findById(7L);
        verify(productMapper).toProduct(request, category);
        verify(productRepository).save(product);
    }

    @Test
    void shouldThrowEntityNotFoundExceptionWhenCategoryDoesNotExist() {
        ProductRequest request = new ProductRequest(
                "Mouse", "Gaming mouse", 10, BigDecimal.valueOf(49.99), 999L
        );

        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.createProduct(request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Category not found with ID: 999");
    }

    @Test
    void shouldPurchaseProductsSuccessfully() {
        ProductPurchaseRequest purchaseRequest = new ProductPurchaseRequest(10L, 2);
        Product product = Product.builder()
                .id(10L)
                .name("Keyboard")
                .availableQuantity(5)
                .price(BigDecimal.valueOf(129.99))
                .build();
        ProductPurchaseResponse expectedResponse = new ProductPurchaseResponse(
                10L, "Keyboard", "Desc", BigDecimal.valueOf(129.99), 2
        );

        when(productRepository.findAllByIdInOrderById(List.of(10L))).thenReturn(List.of(product));
        when(productMapper.toProductPurchaseResponse(any(), eq(2))).thenReturn(expectedResponse);

        List<ProductPurchaseResponse> responses = productService.purchaseProducts(List.of(purchaseRequest));

        assertThat(responses).hasSize(1);
        assertThat(product.getAvailableQuantity()).isEqualTo(3);
    }

    @Test
    void shouldCorrectlyAggregateDuplicateProductIdsInPurchaseRequest() {
        ProductPurchaseRequest req1 = new ProductPurchaseRequest(10L, 2);
        ProductPurchaseRequest req2 = new ProductPurchaseRequest(10L, 3);
        Product product = Product.builder()
                .id(10L)
                .name("Keyboard")
                .availableQuantity(10)
                .price(BigDecimal.valueOf(129.99))
                .build();

        ProductPurchaseResponse resp1 = new ProductPurchaseResponse(10L, "Keyboard", "Desc", BigDecimal.valueOf(129.99), 2);
        ProductPurchaseResponse resp2 = new ProductPurchaseResponse(10L, "Keyboard", "Desc", BigDecimal.valueOf(129.99), 3);

        when(productRepository.findAllByIdInOrderById(List.of(10L))).thenReturn(List.of(product));
        when(productMapper.toProductPurchaseResponse(product, 2)).thenReturn(resp1);
        when(productMapper.toProductPurchaseResponse(product, 3)).thenReturn(resp2);

        List<ProductPurchaseResponse> responses = productService.purchaseProducts(List.of(req1, req2));

        assertThat(responses).hasSize(2);
        assertThat(product.getAvailableQuantity()).isEqualTo(5);
    }

    @Test
    void shouldFailPurchaseWhenAggregatedDuplicateProductQuantityExceedsStock() {
        ProductPurchaseRequest req1 = new ProductPurchaseRequest(10L, 4);
        ProductPurchaseRequest req2 = new ProductPurchaseRequest(10L, 3);
        Product product = Product.builder()
                .id(10L)
                .name("Keyboard")
                .availableQuantity(5)
                .build();

        when(productRepository.findAllByIdInOrderById(List.of(10L))).thenReturn(List.of(product));

        assertThatThrownBy(() -> productService.purchaseProducts(List.of(req1, req2)))
                .isInstanceOf(ProductPurchaseException.class)
                .hasMessageContaining("Not enough quantity available for product ID: 10");
    }

    @Test
    void shouldThrowExceptionWhenProductNotFoundDuringPurchase() {
        ProductPurchaseRequest purchaseRequest = new ProductPurchaseRequest(99L, 1);
        when(productRepository.findAllByIdInOrderById(List.of(99L))).thenReturn(List.of());

        assertThatThrownBy(() -> productService.purchaseProducts(List.of(purchaseRequest)))
                .isInstanceOf(ProductPurchaseException.class)
                .hasMessageContaining("One or more products does not exist");
    }

    @Test
    void shouldThrowExceptionWhenInsufficientStock() {
        ProductPurchaseRequest purchaseRequest = new ProductPurchaseRequest(10L, 10);
        Product product = Product.builder()
                .id(10L)
                .name("Keyboard")
                .availableQuantity(5)
                .build();

        when(productRepository.findAllByIdInOrderById(List.of(10L))).thenReturn(List.of(product));

        assertThatThrownBy(() -> productService.purchaseProducts(List.of(purchaseRequest)))
                .isInstanceOf(ProductPurchaseException.class)
                .hasMessageContaining("Not enough quantity available");
    }

    @Test
    void shouldFindProductById() {
        Product product = Product.builder().id(1L).name("Laptop").build();
        ProductResponse response = new ProductResponse(1L, "Laptop", "Desc", 5, BigDecimal.TEN, 2L, "Cat", "CatDesc");

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productMapper.toProductResponse(product)).thenReturn(response);

        ProductResponse result = productService.findProductById(1L);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Laptop");
    }

    @Test
    void shouldThrowEntityNotFoundExceptionWhenProductNotFoundById() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.findProductById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Product not found with ID: 99");
    }

    @Test
    void shouldFindAllProducts() {
        Product product1 = Product.builder().id(1L).name("Laptop").build();
        Product product2 = Product.builder().id(2L).name("Mouse").build();
        ProductResponse resp1 = new ProductResponse(1L, "Laptop", "Desc", 5, BigDecimal.TEN, 2L, "Cat", "CatDesc");
        ProductResponse resp2 = new ProductResponse(2L, "Mouse", "Desc", 10, BigDecimal.ONE, 2L, "Cat", "CatDesc");

        when(productRepository.findAll()).thenReturn(List.of(product1, product2));
        when(productMapper.toProductResponse(product1)).thenReturn(resp1);
        when(productMapper.toProductResponse(product2)).thenReturn(resp2);

        List<ProductResponse> result = productService.findAllProducts();

        assertThat(result).hasSize(2);
    }
}
