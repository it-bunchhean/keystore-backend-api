package com.it_chhean.ecommerce.product.dto.response;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import com.it_chhean.ecommerce.constants.KeyboardLayout;
import com.it_chhean.ecommerce.constants.ProductBadge;
import com.it_chhean.ecommerce.constants.SwitchType;
import com.it_chhean.ecommerce.constants.ProductStatus;
import com.it_chhean.ecommerce.product.Product;
import com.it_chhean.ecommerce.product.ProductImage;
import com.it_chhean.ecommerce.product.ProductVariant;

public record ProductResponse(
        Long id,
        String slug,
        String name,
        String brand,
        String tagline,
        String description,
        BigDecimal price,
        String currency,
        KeyboardLayout layout,
        SwitchType switchType,
        List<ColorwayResponse> colorways,
        List<String> highlights,
        List<ProductSpecResponse> specs,
        BigDecimal rating,
        Integer reviewCount,
        ProductBadge badge,
        ProductStatus status,
        Long categoryId,
        boolean inStock,
        boolean featured,
        Integer stockQuantity,
        List<String> images
) {

    public static ProductResponse from(Product product) {
        List<ProductVariant> variants = product.getVariants();
        int availableStock = variants.stream()
                .filter(ProductVariant::isActive)
                .mapToInt(variant -> Math.max(0,
                        valueOrZero(variant.getStockQuantity()) - valueOrZero(variant.getReserved())))
                .sum();

        List<ColorwayResponse> colorways = variants.stream()
                .filter(ProductVariant::isActive)
                .map(variant -> new ColorwayResponse(
                        variant.getId(),
                        variant.getName(),
                        variant.getColor(),
                        variant.getImageUrl()))
                .toList();

        List<String> images = product.getImages().stream()
                .sorted(Comparator.comparing(
                        ProductImage::getDisplayOrder,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(ProductImage::getImageUrl)
                .toList();

        return new ProductResponse(
                product.getId(),
                product.getSlug(),
                product.getName(),
                product.getBrand(),
                product.getTagline(),
                product.getDescription(),
                product.getPrice(),
                product.getCurrency(),
                product.getLayout(),
                product.getSwitchType(),
                colorways,
                product.getHighlights() == null ? List.of() : List.copyOf(product.getHighlights()),
                product.getSpecs().stream()
                        .map(spec -> new ProductSpecResponse(spec.getLabel(), spec.getValue()))
                        .toList(),
                product.getRating(),
                product.getReviewCount(),
                product.getBadge(),
                product.getStatus(),
                product.getCategory() != null ? product.getCategory().getId() : null,
                availableStock > 0,
                product.isFeatured(),
                availableStock,
                images
        );
    }

    private static int valueOrZero(Integer value) {
        return value == null ? 0 : value;
    }
}
