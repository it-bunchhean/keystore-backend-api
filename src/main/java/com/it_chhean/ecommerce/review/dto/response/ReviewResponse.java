package com.it_chhean.ecommerce.review.dto.response;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Long productId,
        Long orderItemId,
        String username,
        Integer rating,
        String comment,
        LocalDateTime createdAt
) {}
