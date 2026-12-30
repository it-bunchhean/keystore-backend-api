package com.it_chhean.ecommerce.common.exception;

public class InvalidSortException extends RuntimeException {
    public InvalidSortException(String property) {
        super("Cannot sort by '" + property + "'");
    }
}