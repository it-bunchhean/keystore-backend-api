package com.it_chhean.ecommerce.cart;

import com.it_chhean.ecommerce.cart.dto.response.CartResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartMapper cartMapper;
    /*
    * 1. getCurrentCart
    * 2. getOrCreateCard
    * 3. clearCart
    * 4. getCartTotal
    * 5. getTotalItem
    * */

    public CartResponse getCurrentCart(Long cartId) {
        return null;
    }

    public Cart findByCartId()

}
