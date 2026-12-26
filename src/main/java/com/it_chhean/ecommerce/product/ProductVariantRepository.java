package com.it_chhean.ecommerce.product;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.it_chhean.ecommerce.constants.ProductStatus;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    Optional<ProductVariant> findByIdAndActiveTrueAndProduct_Status(Long id, ProductStatus status);
}
