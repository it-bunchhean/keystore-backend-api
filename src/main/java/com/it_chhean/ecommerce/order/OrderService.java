package com.it_chhean.ecommerce.order;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.it_chhean.ecommerce.address.Address;
import com.it_chhean.ecommerce.address.AddressRepository;
import com.it_chhean.ecommerce.cart.Cart;
import com.it_chhean.ecommerce.cart.CartItem;
import com.it_chhean.ecommerce.cart.CartRepository;
import com.it_chhean.ecommerce.cart.CartService;
import com.it_chhean.ecommerce.common.exception.ConflictException;
import com.it_chhean.ecommerce.common.exception.ResourceNotFoundException;
import com.it_chhean.ecommerce.constants.CartStatus;
import com.it_chhean.ecommerce.constants.OrderStatus;
import com.it_chhean.ecommerce.constants.ProductStatus;
import com.it_chhean.ecommerce.identity.infrastructure.persistence.SpringDataUserRepository;
import com.it_chhean.ecommerce.order.dto.request.PlaceOrderRequest;
import com.it_chhean.ecommerce.order.dto.response.OrderResponse;
import com.it_chhean.ecommerce.product.ProductVariant;
import com.it_chhean.ecommerce.product.ProductVariantRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final BigDecimal SHIPPING_FEE = BigDecimal.ZERO;

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartService cartService;
    private final AddressRepository addressRepository;
    private final ProductVariantRepository variantRepository;
    private final SpringDataUserRepository userRepository;
    private final OrderMapper orderMapper;

    @Transactional
    public OrderResponse placeOrder(Long userId, PlaceOrderRequest request) {
        String idempotencyKey = request.idempotencyKey().trim();
        var existingOrder = orderRepository.findByUser_IdAndIdempotencyKey(userId, idempotencyKey);
        if (existingOrder.isPresent()) {
            return orderMapper.toResponse(existingOrder.get());
        }

        Address address = addressRepository.findByIdAndUser_Id(request.addressId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
        Cart cart = cartService.getActiveCart(userId);
        if (cart.getItems().isEmpty()) {
            throw new ConflictException("Cannot place an order with an empty cart");
        }

        String currency = null;
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            ProductVariant variant = variantRepository
                    .findByIdAndActiveTrueAndProduct_Status(cartItem.getProductVariant().getId(), ProductStatus.ACTIVE)
                    .orElseThrow(() -> new ConflictException("A product in the cart is no longer available"));
            int stock = variant.getStockQuantity() == null ? 0 : variant.getStockQuantity();
            int reserved = variant.getReserved() == null ? 0 : variant.getReserved();
            int available = Math.max(0, stock - reserved);
            if (cartItem.getQuantity() > available) {
                throw new ConflictException("A product in the cart no longer has enough stock");
            }

            String variantCurrency = variant.getCurrency() == null
                    ? "USD" : variant.getCurrency().toUpperCase(Locale.ROOT);
            if (currency != null && !currency.equals(variantCurrency)) {
                throw new ConflictException("All items in an order must use the same currency");
            }
            currency = variantCurrency;
            subtotal = subtotal.add(cartItem.getUnitPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }

        Order order = new Order();
        order.setUser(userRepository.getReferenceById(userId));
        order.setOrderNumber("KS-" + UUID.randomUUID().toString().replace("-", "")
                .substring(0, 16).toUpperCase(Locale.ROOT));
        order.setStatus(OrderStatus.PENDING);
        order.setSubtotal(subtotal);
        order.setShippingFee(SHIPPING_FEE);
        order.setTotal(subtotal.add(SHIPPING_FEE));
        order.setCurrency(currency == null ? "USD" : currency);
        order.setShipName(address.getRecipientName());
        order.setShipPhone(address.getPhone());
        order.setShipAddress(address.getAddressLine());
        order.setShipCity(address.getCity());
        order.setIdempotencyKey(idempotencyKey);

        for (CartItem cartItem : cart.getItems()) {
            ProductVariant variant = cartItem.getProductVariant();
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setVariant(variant);
            orderItem.setSku(variant.getSku());
            orderItem.setProductName(variant.getProduct().getName());
            orderItem.setUnitPrice(cartItem.getUnitPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setSubtotal(cartItem.getUnitPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            order.getItems().add(orderItem);
        }

        Order savedOrder = orderRepository.save(order);
        cart.setStatus(CartStatus.CONVERTED);
        cartRepository.save(cart);
        return orderMapper.toResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders(Long userId) {
        return orderRepository.findAllByUser_IdOrderByCreatedAtDesc(userId).stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUser_Id(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus nextStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (!isValidTransition(order.getStatus(), nextStatus)) {
            throw new ConflictException("Invalid order status transition");
        }
        order.setStatus(nextStatus);
        return orderMapper.toResponse(orderRepository.save(order));
    }

    private boolean isValidTransition(OrderStatus current, OrderStatus next) {
        if (current == next) {
            return true;
        }
        return switch (current) {
            case PENDING -> next == OrderStatus.PAID || next == OrderStatus.CANCELLED;
            case PAID -> next == OrderStatus.PROCESSING || next == OrderStatus.CANCELLED
                    || next == OrderStatus.REFUNDED;
            case PROCESSING -> next == OrderStatus.SHIPPED || next == OrderStatus.CANCELLED;
            case SHIPPED -> next == OrderStatus.DELIVERED;
            case DELIVERED -> next == OrderStatus.REFUNDED;
            case CANCELLED, REFUNDED -> false;
        };
    }
}
