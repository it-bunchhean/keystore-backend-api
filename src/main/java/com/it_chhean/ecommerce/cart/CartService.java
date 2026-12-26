package com.it_chhean.ecommerce.cart;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.it_chhean.ecommerce.cart.dto.response.CartResponse;
import com.it_chhean.ecommerce.common.exception.ResourceNotFoundException;
import com.it_chhean.ecommerce.constants.CartStatus;
import com.it_chhean.ecommerce.identity.infrastructure.persistence.SpringDataUserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final SpringDataUserRepository userRepository;
    private final CartMapper cartMapper;

    @Transactional(readOnly = true)
    public CartResponse getCurrentCart(Long userId) {
        return cartRepository.findByUser_IdAndStatus(userId, CartStatus.ACTIVE)
                .map(cartMapper::toCartResponse)
                .orElseGet(() -> new CartResponse(null, List.of(), 0, BigDecimal.ZERO, null, null));
    }

    @Transactional
    public CartResponse clearCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().clear();
        return cartMapper.toCartResponse(cartRepository.save(cart));
    }

    @Transactional
    public Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUser_IdAndStatus(userId, CartStatus.ACTIVE)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(userRepository.getReferenceById(userId));
                    cart.setStatus(CartStatus.ACTIVE);
                    return cartRepository.save(cart);
                });
    }

    @Transactional(readOnly = true)
    public Cart getActiveCart(Long userId) {
        return cartRepository.findByUser_IdAndStatus(userId, CartStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Active cart not found"));
    }
}
