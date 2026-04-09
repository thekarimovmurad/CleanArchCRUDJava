package com.MyApp.productapi.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class Product {

    private UUID id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer quantity;
    private Instant createdAt;
    private Instant updatedAt;
    private Long version;

    private Product() {}

    public Product(UUID id, String name, String description,
                   BigDecimal price, Integer quantity,
                   Instant createdAt, Instant updatedAt, Long version) {
        validate(name, price, quantity);
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.version = version;
    }

    public static Product create(String name, String description,
                                 BigDecimal price, Integer quantity) {
        validate(name, price, quantity);
        Instant now = Instant.now();
        return new Product(UUID.randomUUID(), name, description,
                price, quantity, now, now, 0L);
    }

    public void update(String name, String description,
                       BigDecimal price, Integer quantity) {
        validate(name, price, quantity);
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
        this.updatedAt = Instant.now();
    }

    public void patch(String name, String description,
                      BigDecimal price, Integer quantity) {
        if (name != null) {
            if (name.isBlank()) {
                throw new IllegalArgumentException("Product name cannot be blank");
            }
            this.name = name;
        }
        if (description != null) {
            this.description = description;
        }
        if (price != null) {
            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Price must be greater than 0");
            }
            this.price = price;
        }
        if (quantity != null) {
            if (quantity < 0) {
                throw new IllegalArgumentException("Quantity cannot be negative");
            }
            this.quantity = quantity;
        }
        this.updatedAt = Instant.now();
    }

    private static void validate(String name, BigDecimal price, Integer quantity) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be blank");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0");
        }
        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public Integer getQuantity() { return quantity; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Long getVersion() { return version; }
}