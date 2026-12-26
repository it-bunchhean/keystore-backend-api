package com.it_chhean.ecommerce.cart;

import com.it_chhean.ecommerce.constants.CartStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByUser_IdAndStatus(Long userId, CartStatus status);

}
