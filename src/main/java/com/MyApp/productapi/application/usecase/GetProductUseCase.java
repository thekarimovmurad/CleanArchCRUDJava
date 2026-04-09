package com.MyApp.productapi.application.usecase;

import com.MyApp.productapi.application.dto.ProductResponse;
import com.MyApp.productapi.application.mapper.ProductMapper;
import com.MyApp.productapi.application.port.ProductPersistencePort;
import com.MyApp.productapi.domain.exception.ProductNotFoundException;
import com.MyApp.productapi.domain.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetProductUseCase {

    private static final Logger log = LoggerFactory.getLogger(GetProductUseCase.class);

    private final ProductPersistencePort persistencePort;
    private final ProductMapper productMapper;

    public GetProductUseCase(ProductPersistencePort persistencePort,
                             ProductMapper productMapper) {
        this.persistencePort = persistencePort;
        this.productMapper = productMapper;
    }

    @Transactional(readOnly = true)
    public ProductResponse execute(UUID id) {
        log.info("Fetching product with id: {}", id);

        Product product = persistencePort.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        return productMapper.toResponse(product);
    }
}