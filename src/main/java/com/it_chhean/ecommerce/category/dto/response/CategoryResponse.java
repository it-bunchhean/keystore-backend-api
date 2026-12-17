package com.it_chhean.ecommerce.category.dto.response;

import com.it_chhean.ecommerce.category.Category;
import java.time.Instant;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        String slug,
        String imageUrl,
        boolean isActive,
        Instant createdAt,
        Instant updatedAt
)  {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getSlug(),
                category.getImageUrl(),
                category.isActive(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
