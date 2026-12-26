package com.it_chhean.ecommerce.product.dto.response;

import java.math.BigDecimal;

import com.it_chhean.ecommerce.constants.KeyboardLayout;
import com.it_chhean.ecommerce.constants.SwitchType;

public record VariantResponse(
        Long id,
        String sku,
        String name,
        String color,
        String imageUrl,
        KeyboardLayout layout,
        SwitchType switchType,
        BigDecimal price,
        String currency,
        Integer stock,
        Integer reserved,
        boolean active
) {}
