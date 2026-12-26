package com.it_chhean.ecommerce.order.dto.request;

import com.it_chhean.ecommerce.constants.OrderStatus;

import jakarta.validation.constraints.NotNull;

public record OrderStatusRequest(@NotNull OrderStatus status) {}
