package com.MyApp.productapi.application.port;

import com.MyApp.productapi.domain.model.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductPersistencePort {

    Product create(Product product);

    Product update(Product product);

    Optional<Product> findById(UUID id);

    List<Product> findAll(int offset, int size, String sortBy, String sortDirection);

    long count();

    void deleteById(UUID id);

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, UUID id);
}