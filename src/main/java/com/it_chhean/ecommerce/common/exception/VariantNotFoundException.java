package com.it_chhean.ecommerce.common.exception;

import org.springframework.http.HttpStatus;

public class VariantNotFoundException extends AppException {

    public VariantNotFoundException(Long id) {
        super(HttpStatus.NOT_FOUND, "Product variant not found with id: " + id);
    }

}
