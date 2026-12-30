package com.it_chhean.ecommerce.product.mapper;

import org.springframework.stereotype.Component;

import com.it_chhean.ecommerce.product.Product;
import com.it_chhean.ecommerce.product.ProductVariant;
import com.it_chhean.ecommerce.product.dto.request.VariantRequest;
import com.it_chhean.ecommerce.product.dto.response.ProductResponse;
import com.it_chhean.ecommerce.product.dto.response.VariantResponse;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {
        return ProductResponse.from(product);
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
