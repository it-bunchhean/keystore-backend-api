package com.it_chhean.ecommerce.order;

import java.util.List;

import org.springframework.stereotype.Component;

import com.it_chhean.ecommerce.order.dto.response.OrderItemResponse;
import com.it_chhean.ecommerce.order.dto.response.OrderResponse;

@Component
public class OrderMapper {

    public OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(this::toItemResponse)
                .toList();
        return new OrderResponse(order.getId(), order.getOrderNumber(), order.getStatus(),
                order.getSubtotal(), order.getShippingFee(), order.getTotal(), order.getCurrency(),
                order.getShipName(), order.getShipPhone(), order.getShipAddress(), order.getShipCity(),
                items, order.getCreatedAt(), order.getUpdatedAt());
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(item.getId(), item.getVariant().getId(), item.getSku(),
                item.getProductName(), item.getUnitPrice(), item.getQuantity(), item.getSubtotal());
    }
}
