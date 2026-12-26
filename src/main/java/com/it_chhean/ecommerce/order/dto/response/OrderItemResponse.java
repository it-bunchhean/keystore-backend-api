package com.it_chhean.ecommerce.order.dto.response;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        Long variantId,
        String sku,
        String productName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal subtotal
) {}
