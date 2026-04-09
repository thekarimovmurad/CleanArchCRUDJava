package com.MyApp.productapi.application.usecase;

import com.MyApp.productapi.application.dto.ProductResponse;
import com.MyApp.productapi.application.dto.UpdateProductRequest;
import com.MyApp.productapi.application.mapper.ProductMapper;
import com.MyApp.productapi.application.port.ProductPersistencePort;
import com.MyApp.productapi.domain.exception.DuplicateProductException;
import com.MyApp.productapi.domain.exception.ProductNotFoundException;
import com.MyApp.productapi.domain.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UpdateProductUseCase {

    private static final Logger log = LoggerFactory.getLogger(UpdateProductUseCase.class);

    private final ProductPersistencePort persistencePort;
    private final ProductMapper productMapper;

    public UpdateProductUseCase(ProductPersistencePort persistencePort,
                                ProductMapper productMapper) {
        this.persistencePort = persistencePort;
        this.productMapper = productMapper;
    }

    @Transactional
    public ProductResponse execute(UUID id, UpdateProductRequest request) {
        log.info("Updating product with id: {}", id);

        Product product = persistencePort.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if (persistencePort.existsByNameAndIdNot(request.name(), id)) {
            throw new DuplicateProductException(request.name());
        }

        product.update(request.name(), request.description(),
                request.price(), request.quantity());

        Product saved = persistencePort.update(product);
        log.info("Product updated: {}", id);

        return productMapper.toResponse(saved);
    }
}