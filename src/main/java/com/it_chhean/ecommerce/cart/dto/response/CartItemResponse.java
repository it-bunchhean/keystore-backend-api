package com.it_chhean.ecommerce.cart.dto.response;

import java.math.BigDecimal;

public record CartItemResponse(

        Long id,
        Long variantId,
        String productName,
        String variantName,
        String imageUrl,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal

) {}
