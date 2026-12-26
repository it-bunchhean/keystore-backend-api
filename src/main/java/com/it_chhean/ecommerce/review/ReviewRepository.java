package com.it_chhean.ecommerce.review;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    @EntityGraph(attributePaths = {"user", "product", "orderItem"})
    List<Review> findAllByProduct_IdOrderByCreatedAtDesc(Long productId);

    Optional<Review> findByIdAndUser_Id(Long id, Long userId);

    boolean existsByOrderItem_Id(Long orderItemId);

    long countByProduct_Id(Long productId);

    @Query("select avg(r.rating) from Review r where r.product.id = :productId")
    Double findAverageRatingByProductId(@Param("productId") Long productId);
}
