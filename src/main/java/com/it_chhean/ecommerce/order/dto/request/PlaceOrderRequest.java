package com.it_chhean.ecommerce.order.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PlaceOrderRequest(
        @NotNull Long addressId,
        @NotBlank @Size(max = 100) String idempotencyKey
) {}
