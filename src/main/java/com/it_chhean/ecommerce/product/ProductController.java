package com.it_chhean.ecommerce.product;

import com.it_chhean.ecommerce.common.PageResponse;
import com.it_chhean.ecommerce.product.dto.ProductFilter;
import com.it_chhean.ecommerce.product.dto.request.VariantRequest;
import com.it_chhean.ecommerce.product.dto.request.UpdateProductRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.it_chhean.ecommerce.product.dto.request.CreateProductRequest;
import com.it_chhean.ecommerce.product.dto.response.ProductResponse;
import com.it_chhean.ecommerce.product.dto.response.VariantResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Public product catalog and administrator product management")
public class ProductController {

    private final ProductService productService;

    @GetMapping
    @Operation(summary = "List active products")
    public Page<ProductResponse> getProducts(
            @PageableDefault(size = 20, sort = "name") Pageable pageable
    ) {
        return productService.getProducts(pageable);
    }

    @GetMapping("/admin")
    @Operation(summary = "List products for administrators, including non-active products")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<ProductResponse> getAllProducts(
            @PageableDefault(size = 20, sort = "name") Pageable pageable
    ) {
        return productService.getAllProducts(pageable);
    }

    @GetMapping("/id/{productId}")
    @Operation(summary = "Get a product by ID for administrators")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse getProductById(@PathVariable Long productId) {
        return productService.getProductById(productId);
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get an active product by slug")
    public ProductResponse getProduct(@PathVariable String slug) {
        return productService.getProduct(slug);
    }

    @PutMapping("/{productId}")
    @Operation(summary = "Replace editable product fields")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody UpdateProductRequest request
    ) {
        return productService.updateProduct(productId, request);
    }

    @GetMapping("/{productId}/variants")
    @Operation(summary = "List a product's variants for administrators")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<VariantResponse> getProductVariants(
            @PathVariable Long productId,
            @PageableDefault(size = 50, sort = "id") Pageable pageable
    ) {
        return productService.getProductVariants(productId, pageable);
    }

    @GetMapping("/{productId}/variants/{variantId}")
    @Operation(summary = "Get a product variant for administrators")
    @PreAuthorize("hasRole('ADMIN')")
    public VariantResponse getProductVariant(@PathVariable Long productId, @PathVariable Long variantId) {
        return productService.getProductVariant(productId, variantId);
    }

    @PostMapping
    @Operation(summary = "Create a product")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody CreateProductRequest request
        ) {
        ProductResponse response =
                productService.createProduct(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @DeleteMapping("/{productId}")
    @Operation(summary = "Delete a product")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long productId) {
        productService.deleteProduct(productId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{productId}/variants")
    @Operation(summary = "Add a product variant")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VariantResponse> addVariant(
            @PathVariable Long productId,
            @Valid @RequestBody VariantRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.addVariant(productId, request));
    }

    @PatchMapping("/{productId}/variants/{variantId}")
    @Operation(summary = "Update a product variant")
    @PreAuthorize("hasRole('ADMIN')")
    public VariantResponse updateVariant(
            @PathVariable Long productId,
            @PathVariable Long variantId,
            @Valid @RequestBody VariantRequest request
    ) {
        return productService.updateVariant(productId, variantId, request);
    }

    @DeleteMapping("/{productId}/variants/{variantId}")
    @Operation(summary = "Deactivate a product variant")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateVariant(
            @PathVariable Long productId,
            @PathVariable Long variantId
    ) {
        productService.deactivateVariant(productId, variantId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<PageResponse<ProductResponse>> search(
            @Valid @ModelAttribute ProductFilter filter,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
                return ResponseEntity.ok(productService.search(filter, pageable));
    }
}
