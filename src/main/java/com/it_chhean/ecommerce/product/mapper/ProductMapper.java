package com.it_chhean.ecommerce.product.mapper;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.it_chhean.ecommerce.product.Product;
import com.it_chhean.ecommerce.product.ProductImage;
import com.it_chhean.ecommerce.product.ProductVariant;
import com.it_chhean.ecommerce.product.dto.request.VariantRequest;
import com.it_chhean.ecommerce.product.dto.response.ColorwayResponse;
import com.it_chhean.ecommerce.product.dto.response.ProductResponse;
import com.it_chhean.ecommerce.product.dto.response.ProductSpecResponse;
import com.it_chhean.ecommerce.product.dto.response.VariantResponse;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {

        List<ColorwayResponse> colorways =
                product.getVariants().stream()
                        .filter(ProductVariant::isActive)
                        .map(variant -> new ColorwayResponse(
                                variant.getId(),
                                variant.getName(),
                                variant.getColor(),
                                variant.getImageUrl()
                        ))
                        .toList();

        List<ProductSpecResponse> specs =
                product.getSpecs().stream()
                        .map(spec -> new ProductSpecResponse(
                                spec.getLabel(),
                                spec.getValue()
                        ))
                        .toList();

        int totalStock = product.getVariants().stream()
                .filter(ProductVariant::isActive)
                .mapToInt(variant -> Math.max(0,
                        (variant.getStockQuantity() == null ? 0 : variant.getStockQuantity())
                        - (variant.getReserved() == null ? 0 : variant.getReserved())))
                .sum();

        List<String> images = product.getImages().stream()
                .sorted(Comparator.comparing(
                        ProductImage::getDisplayOrder,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ))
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
                product.getHighlights(),
                specs,
                product.getRating(),
                product.getReviewCount(),
                product.getBadge(),
                product.getStatus(),
                product.getCategory().getId(),
                totalStock > 0,
                product.isFeatured(),
                totalStock,
                images
        );
    }

    public ProductVariant toVariant(VariantRequest request) {
        ProductVariant variant = new ProductVariant();

        variant.setSku(request.sku());
        variant.setName(request.name());
        variant.setColor(request.color());
        variant.setImageUrl(request.imageUrl());
        variant.setLayout(request.keyboardLayout());
        variant.setSwitchType(request.switchType());
        variant.setPrice(request.price());
        variant.setCurrency(request.currency() == null
                ? "USD" : request.currency().trim().toUpperCase(java.util.Locale.ROOT));
        variant.setStockQuantity(request.stock());
        variant.setReserved(0);
        variant.setActive(true);

        return variant;
    }

    public VariantResponse toVariantResponse(ProductVariant variant) {
        return new VariantResponse(
                variant.getId(),
                variant.getSku(),
                variant.getName(),
                variant.getColor(),
                variant.getImageUrl(),
                variant.getLayout(),
                variant.getSwitchType(),
                variant.getPrice(),
                variant.getCurrency(),
                variant.getStockQuantity(),
                variant.getReserved(),
                variant.isActive()
        );
    }

}
