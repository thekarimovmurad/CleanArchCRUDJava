package com.MyApp.productapi.application.usecase;

import com.MyApp.productapi.application.dto.CreateProductRequest;
import com.MyApp.productapi.application.dto.ProductResponse;
import com.MyApp.productapi.application.mapper.ProductMapper;
import com.MyApp.productapi.application.port.ProductPersistencePort;
import com.MyApp.productapi.domain.exception.DuplicateProductException;
import com.MyApp.productapi.domain.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateProductUseCase {

    private static final Logger log = LoggerFactory.getLogger(CreateProductUseCase.class);

    private final ProductPersistencePort persistencePort;
    private final ProductMapper productMapper;

    public CreateProductUseCase(ProductPersistencePort persistencePort,
                                ProductMapper productMapper) {
        this.persistencePort = persistencePort;
        this.productMapper = productMapper;
    }

    @Transactional
    public ProductResponse execute(CreateProductRequest request) {
        log.info("Creating product with name: {}", request.name());

        if (persistencePort.existsByName(request.name())) {
            throw new DuplicateProductException(request.name());
        }

        Product product = Product.create(
                request.name(),
                request.description(),
                request.price(),
                request.quantity()
        );

        Product saved = persistencePort.create(product);
        log.info("Product created with id: {}", saved.getId());

        return productMapper.toResponse(saved);
    }
}