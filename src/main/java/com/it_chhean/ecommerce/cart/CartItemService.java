package com.it_chhean.ecommerce.cart;

import com.it_chhean.ecommerce.cart.dto.request.CartItemRequest;
import com.it_chhean.ecommerce.cart.dto.response.CartItemResponse;
import com.it_chhean.ecommerce.common.exception.ResourceNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.List;

@Service
@AllArgsConstructor
public class CartItemService {

    private final CartItemRepository cartItemRepository;
    private final CartMapper cartMapper;
    /*
    * 1. addItem
    * 2. updateQty
    * 3. removeItem
    * 4. getCartItems
    * */

    public CartItemResponse addItem(CartItemRequest request) {
        return null;
    }

    public CartItemResponse updateQty(Long cartId, CartItemRequest request) {
        return null;
    }

    public void removeItem(Long cartId) {

        if (!cartItemRepository.existsById(cartId)) {
            throw new ResourceNotFoundException("...");
        }

        cartItemRepository.deleteByCartId(cartId);
    }

    public List<CartItemResponse> getCartItems() {
        return List.of();
    }
}
