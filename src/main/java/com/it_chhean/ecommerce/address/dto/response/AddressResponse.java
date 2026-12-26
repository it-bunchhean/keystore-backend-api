package com.it_chhean.ecommerce.address.dto.response;

public record AddressResponse(
        Long id,
        String recipientName,
        String phone,
        String addressLine,
        String city,
        boolean defaultAddress
) {}
