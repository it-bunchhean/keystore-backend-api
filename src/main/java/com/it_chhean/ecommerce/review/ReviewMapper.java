package com.it_chhean.ecommerce.review;

import org.springframework.stereotype.Component;

import com.it_chhean.ecommerce.review.dto.response.ReviewResponse;

@Component
public class ReviewMapper {

    public ReviewResponse toResponse(Review review) {
        return new ReviewResponse(review.getId(), review.getProduct().getId(),
                review.getOrderItem().getId(), review.getUser().getUsername(),
                review.getRating(), review.getComment(), review.getCreatedAt());
    }
}
