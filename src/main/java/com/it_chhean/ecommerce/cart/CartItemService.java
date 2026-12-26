package com.it_chhean.ecommerce.cart;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.it_chhean.ecommerce.cart.dto.request.CartItemRequest;
import com.it_chhean.ecommerce.cart.dto.response.CartItemResponse;
import com.it_chhean.ecommerce.common.exception.ConflictException;
import com.it_chhean.ecommerce.common.exception.ResourceNotFoundException;
import com.it_chhean.ecommerce.constants.ProductStatus;
import com.it_chhean.ecommerce.product.ProductVariant;
import com.it_chhean.ecommerce.product.ProductVariantRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartItemService {

    private final CartItemRepository cartItemRepository;
    private final ProductVariantRepository variantRepository;
    private final CartService cartService;
    private final CartMapper cartMapper;

    @Transactional
    public CartItemResponse addItem(Long userId, CartItemRequest request) {
        Cart cart = cartService.getOrCreateCart(userId);
        ProductVariant variant = getPurchasableVariant(request.variantId());

        CartItem item = cartItemRepository
                .findByCart_IdAndProductVariant_Id(cart.getId(), variant.getId())
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setCart(cart);
                    newItem.setProductVariant(variant);
                    newItem.setQuantity(0);
                    newItem.setUnitPrice(variant.getPrice());
                    cart.getItems().add(newItem);
                    return newItem;
                });

        long requestedQuantity = (long) item.getQuantity() + request.quantity();
        ensureAvailable(variant, requestedQuantity);
        item.setQuantity(Math.toIntExact(requestedQuantity));
        item.setUnitPrice(variant.getPrice());
        return cartMapper.toCartItemResponse(cartItemRepository.save(item));
    }

    @Transactional
    public CartItemResponse updateQuantity(Long userId, Long itemId, Integer quantity) {
        Cart cart = cartService.getActiveCart(userId);
        CartItem item = cartItemRepository.findByIdAndCart_Id(itemId, cart.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        ProductVariant variant = getPurchasableVariant(item.getProductVariant().getId());

        ensureAvailable(variant, quantity);
        item.setQuantity(quantity);
        return cartMapper.toCartItemResponse(cartItemRepository.save(item));
    }

    @Transactional
    public void removeItem(Long userId, Long itemId) {
        Cart cart = cartService.getActiveCart(userId);
        CartItem item = cartItemRepository.findByIdAndCart_Id(itemId, cart.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        cart.getItems().remove(item);
        cartItemRepository.delete(item);
    }

    @Transactional(readOnly = true)
    public List<CartItemResponse> getCartItems(Long userId) {
        return cartService.getCurrentCart(userId).items();
    }

    private ProductVariant getPurchasableVariant(Long variantId) {
        return variantRepository
                .findByIdAndActiveTrueAndProduct_Status(variantId, ProductStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Product variant not found"));
    }

    private void ensureAvailable(ProductVariant variant, long requestedQuantity) {
        int stock = variant.getStockQuantity() == null ? 0 : variant.getStockQuantity();
        int reserved = variant.getReserved() == null ? 0 : variant.getReserved();
        int available = Math.max(0, stock - reserved);
        if (requestedQuantity > available) {
            throw new ConflictException("Requested quantity exceeds available stock");
        }
    }
}
