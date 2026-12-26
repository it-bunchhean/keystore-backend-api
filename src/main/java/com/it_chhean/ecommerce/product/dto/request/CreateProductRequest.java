package com.it_chhean.ecommerce.product.dto.request;

import java.math.BigDecimal;
import java.util.List;

import com.it_chhean.ecommerce.constants.ProductBadge;
import com.it_chhean.ecommerce.constants.KeyboardLayout;
import com.it_chhean.ecommerce.constants.ProductStatus;
import com.it_chhean.ecommerce.constants.SwitchType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateProductRequest (

    @NotBlank
    @Size(max = 160)
    String name,

    @Size(max = 100)
    String brand,

    @NotBlank
    @Size(max = 180)
    @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*", message = "must be a lowercase URL slug")
    String slug,

    String tagline,

    String description,

    @NotNull
    @DecimalMin("0.01")
    BigDecimal price,

    @Pattern(regexp = "[A-Za-z]{3}", message = "must be a three-letter currency code")
    String currency,

    KeyboardLayout layout,

    SwitchType switchType,

    @NotNull
    Long categoryId,

    @Size(max = 20)
    List<String> highlights,

    @Valid
    @Size(max = 50)
    List<ProductSpecRequest> specs,

    @Valid
    @Size(max = 100)
    List<CreateVariantRequest> variants,

    @Size(max = 20)
    List<@NotBlank String> images,

    boolean featured,

    ProductBadge badge,

    ProductStatus status

) {}
