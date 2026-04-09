package com.MyApp.productapi.domain.exception;

import java.util.UUID;

public class ProductNotFoundException extends RuntimeException {

    private final UUID productId;

    public ProductNotFoundException(UUID productId) {
        super("Product with id '" + productId + "' not found");
        this.productId = productId;
    }

    public UUID getProductId() {
        return productId;
    }
}