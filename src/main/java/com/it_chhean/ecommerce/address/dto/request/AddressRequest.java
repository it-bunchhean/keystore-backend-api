package com.it_chhean.ecommerce.address.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressRequest(
        @NotBlank @Size(max = 160) String recipientName,
        @NotBlank @Size(max = 40) String phone,
        @NotBlank @Size(max = 500) String addressLine,
        @NotBlank @Size(max = 120) String city,
        boolean defaultAddress
) {}
