package com.microservices.cart_service.exception.wrapper;

public class CartItemNotFoundException extends RuntimeException {
    public CartItemNotFoundException() {
        super();
    }

    public CartItemNotFoundException(String message) {
        super(message);
    }
}
