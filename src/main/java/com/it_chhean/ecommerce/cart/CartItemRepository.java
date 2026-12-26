package com.it_chhean.ecommerce.cart;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCart_IdAndProductVariant_Id(
        Long cartId,
        Long variantId
    );

    List<CartItem> findByCart_Id(Long cartId);

    Optional<CartItem> findByIdAndCart_Id(
        Long itemId,
        Long cartId
    );

    void deleteByCart_Id(Long cartId);

}
