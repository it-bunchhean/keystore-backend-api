package com.it_chhean.ecommerce.product;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.it_chhean.ecommerce.constants.ProductStatus;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    Optional<ProductVariant> findByIdAndActiveTrueAndProduct_Status(Long id, ProductStatus status);

    Page<ProductVariant> findAllByProduct_Id(Long productId, Pageable pageable);

    Optional<ProductVariant> findByIdAndProduct_Id(Long id, Long productId);
}
