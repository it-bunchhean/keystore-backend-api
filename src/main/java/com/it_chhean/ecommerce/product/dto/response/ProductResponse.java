package com.it_chhean.ecommerce.product.dto.response;

import java.math.BigDecimal;
import java.util.List;
import com.it_chhean.ecommerce.constants.KeyboardLayout;
import com.it_chhean.ecommerce.constants.ProductBadge;
import com.it_chhean.ecommerce.constants.SwitchType;
import com.it_chhean.ecommerce.constants.ProductStatus;

public record ProductResponse(

    Long id,
    String slug,
    String name,
    String brand,
    String tagline,
    String description,

    BigDecimal price,
    String currency,

    KeyboardLayout layout,
    SwitchType switchType,

    List<ColorwayResponse> colorways,

    List<String> highlights,
    List<ProductSpecResponse> specs,

    BigDecimal rating,
    Integer reviewCount,

    ProductBadge badge,
    ProductStatus status,
    Long categoryId,

    boolean inStock,
    boolean featured,

    Integer stockQuantity,

    List<String> images

) {}
