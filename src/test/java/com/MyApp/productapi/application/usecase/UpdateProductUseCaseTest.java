package com.MyApp.productapi.application.usecase;

import com.MyApp.productapi.application.dto.ProductResponse;
import com.MyApp.productapi.application.dto.UpdateProductRequest;
import com.MyApp.productapi.application.mapper.ProductMapper;
import com.MyApp.productapi.application.port.ProductPersistencePort;
import com.MyApp.productapi.domain.exception.DuplicateProductException;
import com.MyApp.productapi.domain.exception.ProductNotFoundException;
import com.MyApp.productapi.domain.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateProductUseCaseTest {

    @Mock
    private ProductPersistencePort persistencePort;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private UpdateProductUseCase useCase;

    private UUID productId;
    private Product existingProduct;

    @BeforeEach
    void setUp() {
        productId = UUID.randomUUID();
        Instant now = Instant.now();
        existingProduct = new Product(productId, "Old Name", "old desc",
                new BigDecimal("100"), 5, now, now, 1L);
    }

    @Test
    @DisplayName("product exists, name unique → update succeeds")
    void shouldUpdateSuccessfully() {
        UpdateProductRequest request = new UpdateProductRequest(
                "New Name", "new desc", new BigDecimal("200"), 10);

        when(persistencePort.findById(productId))
                .thenReturn(Optional.of(existingProduct));
        when(persistencePort.existsByNameAndIdNot("New Name", productId))
                .thenReturn(false);
        when(persistencePort.update(any(Product.class)))
                .thenReturn(existingProduct);
        when(productMapper.toResponse(any()))
                .thenReturn(new ProductResponse(productId, "New Name", "new desc",
                        new BigDecimal("200"), 10, Instant.now(), Instant.now(), 2L));

        ProductResponse result = useCase.execute(productId, request);

        assertEquals("New Name", result.name());
        verify(persistencePort).update(any(Product.class));
    }

    @Test
    @DisplayName("product not found → throws ProductNotFoundException")
    void shouldThrowWhenNotFound() {
        when(persistencePort.findById(productId))
                .thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> useCase.execute(productId,
                        new UpdateProductRequest("X", "X", new BigDecimal("1"), 1)));

        verify(persistencePort, never()).update(any());
    }

    @Test
    @DisplayName("new name conflicts with another product → throws DuplicateProductException")
    void shouldThrowOnDuplicateName() {
        UpdateProductRequest request = new UpdateProductRequest(
                "Taken Name", "desc", new BigDecimal("100"), 5);

        when(persistencePort.findById(productId))
                .thenReturn(Optional.of(existingProduct));
        when(persistencePort.existsByNameAndIdNot("Taken Name", productId))
                .thenReturn(true);

        assertThrows(DuplicateProductException.class,
                () -> useCase.execute(productId, request));

        verify(persistencePort, never()).update(any());
    }
}