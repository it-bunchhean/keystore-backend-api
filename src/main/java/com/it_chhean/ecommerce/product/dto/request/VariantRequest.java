package com.it_chhean.ecommerce.product.dto.request;

import java.math.BigDecimal;

import com.it_chhean.ecommerce.constants.KeyboardLayout;
import com.it_chhean.ecommerce.constants.SwitchType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VariantRequest(

        @NotBlank
        @Size(max = 100)
        String sku,

        @Size(max = 120)
        String name,

        String color,
        @Size(max = 2048)
        String imageUrl,
        KeyboardLayout keyboardLayout,
        SwitchType switchType,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal price,

        @Pattern(regexp = "[A-Za-z]{3}", message = "must be a three-letter currency code")
        String currency,

        @NotNull
        @Min(0)
        Integer stock
) {}
