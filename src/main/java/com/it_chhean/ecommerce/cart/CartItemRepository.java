package com.it_chhean.ecommerce.cart;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCartIdAndVariantId(
        Long cartId,
        Long variantId
    );

    List<CartItem> findByCartId(Long cartId);

    Optional<CartItem> findByIdAndCartId(
        Long itemId,
        Long cartId
    );

    void deleteByCartId(Long cartId);

}
