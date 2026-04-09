package com.MyApp.productapi.application.usecase;

import com.MyApp.productapi.application.dto.PatchProductRequest;
import com.MyApp.productapi.application.dto.ProductResponse;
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
public class PatchProductUseCase {

    private static final Logger log = LoggerFactory.getLogger(PatchProductUseCase.class);

    private final ProductPersistencePort persistencePort;
    private final ProductMapper productMapper;

    public PatchProductUseCase(ProductPersistencePort persistencePort,
                               ProductMapper productMapper) {
        this.persistencePort = persistencePort;
        this.productMapper = productMapper;
    }

    @Transactional
    public ProductResponse execute(UUID id, PatchProductRequest request) {
        log.info("Patching product with id: {}", id);

        Product product = persistencePort.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if (request.getName() != null
                && persistencePort.existsByNameAndIdNot(request.getName(), id)) {
            throw new DuplicateProductException(request.getName());
        }

        product.patch(request.getName(), request.getDescription(),
                request.getPrice(), request.getQuantity());

        Product saved = persistencePort.update(product);
        log.info("Product patched: {}", id);

        return productMapper.toResponse(saved);
    }
}