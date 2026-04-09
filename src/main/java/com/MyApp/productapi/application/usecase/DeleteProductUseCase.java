package com.MyApp.productapi.application.usecase;

import com.MyApp.productapi.application.port.ProductPersistencePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DeleteProductUseCase {

    private static final Logger log = LoggerFactory.getLogger(DeleteProductUseCase.class);

    private final ProductPersistencePort persistencePort;

    public DeleteProductUseCase(ProductPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    @Transactional
    public void execute(UUID id) {
        log.info("Deleting product with id: {}", id);
        persistencePort.deleteById(id);
        log.info("Product deleted (or already absent): {}", id);
    }
}