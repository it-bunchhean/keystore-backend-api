package com.it_chhean.ecommerce.cart;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.it_chhean.ecommerce.cart.dto.request.CartItemRequest;
import com.it_chhean.ecommerce.cart.dto.request.UpdateCartItemRequest;
import com.it_chhean.ecommerce.cart.dto.response.CartItemResponse;
import com.it_chhean.ecommerce.cart.dto.response.CartResponse;
import com.it_chhean.ecommerce.identity.infrastructure.security.user.CustomUserDetails;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final CartItemService cartItemService;

    @GetMapping
    public CartResponse getCurrentCart(@AuthenticationPrincipal CustomUserDetails user) {
        return cartService.getCurrentCart(user.getId());
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal CustomUserDetails user) {
        cartService.clearCart(user.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/items")
    public List<CartItemResponse> getCartItems(@AuthenticationPrincipal CustomUserDetails user) {
        return cartItemService.getCartItems(user.getId());
    }

    @PostMapping("/items")
    public ResponseEntity<CartItemResponse> addItem(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody CartItemRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cartItemService.addItem(user.getId(), request));
    }

    @PutMapping("/items/{itemId}")
    public CartItemResponse updateItemQuantity(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        return cartItemService.updateQuantity(user.getId(), itemId, request.quantity());
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> removeItem(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long itemId
    ) {
        cartItemService.removeItem(user.getId(), itemId);
        return ResponseEntity.noContent().build();
    }
}
