package com.it_chhean.ecommerce.cart;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CartItemService {

    private final CartItemRepository cartItemRepository;
    /*
    * 1. addItem
    * 2. updateQty
    * 3. removeItem
    * 4. getCartItems
    * */


}
