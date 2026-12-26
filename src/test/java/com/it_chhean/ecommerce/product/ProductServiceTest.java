package com.it_chhean.ecommerce.product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.it_chhean.ecommerce.category.Category;
import com.it_chhean.ecommerce.category.CategoryRepository;
import com.it_chhean.ecommerce.common.exception.ConflictException;
import com.it_chhean.ecommerce.constants.ProductStatus;
import com.it_chhean.ecommerce.product.dto.request.UpdateProductRequest;
import com.it_chhean.ecommerce.product.mapper.ProductMapper;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private ProductVariantRepository productVariantRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private ProductMapper productMapper;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository, productVariantRepository,
                categoryRepository, productMapper);
    }

    @Test
    void updateProductReplacesEditableFieldsAndCollections() {
        Product product = new Product();
        product.setId(10L);
        product.setSlug("old-name");
        Category category = new Category();
        category.setId(2L);

        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(categoryRepository.findByIdAndActiveTrue(2L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateProductRequest request = new UpdateProductRequest(
                "Updated Keyboard", "KeyCo", "updated-keyboard", null, "Description",
                new BigDecimal("79.90"), "usd", null, null, 2L,
                List.of("Compact"), List.of(), List.of("https://img.example/kb.png"),
                true, null, ProductStatus.ACTIVE);

        productService.updateProduct(10L, request);

        assertEquals("Updated Keyboard", product.getName());
        assertEquals("KeyCo", product.getBrand());
        assertEquals("updated-keyboard", product.getSlug());
        assertEquals("USD", product.getCurrency());
        assertEquals(ProductStatus.ACTIVE, product.getStatus());
        assertEquals(1, product.getImages().size());
        assertEquals("Compact", product.getHighlights().getFirst());
        assertEquals(category, product.getCategory());
        verify(productRepository).save(product);
    }

    @Test
    void updateProductRejectsDuplicateSlug() {
        Product product = new Product();
        product.setId(10L);
        product.setSlug("old-name");
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(productRepository.existsBySlugAndIdNot("taken", 10L)).thenReturn(true);

        UpdateProductRequest request = new UpdateProductRequest(
                "Updated", null, "taken", null, null, BigDecimal.TEN, null,
                null, null, 2L, null, null, null, false, null, ProductStatus.DRAFT);

        assertThrows(ConflictException.class, () -> productService.updateProduct(10L, request));
        verify(productRepository, never()).save(any(Product.class));
        verify(categoryRepository, never()).findByIdAndActiveTrue(any());
    }
}
