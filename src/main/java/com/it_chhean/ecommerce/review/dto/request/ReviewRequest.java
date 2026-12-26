package com.it_chhean.ecommerce.review.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @NotNull Long orderItemId,
        @NotNull @Min(1) @Max(5) Integer rating,
        @Size(max = 5000) String comment
) {}
