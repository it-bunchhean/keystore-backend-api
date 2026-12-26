package com.it_chhean.ecommerce.cart;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    /*
    * 1. getCurrentCart
    * 2. getOrCreateCard
    * 3. clearCart
    * 4. getCartTotal
    * 5. getTotalItem
    * */

}
