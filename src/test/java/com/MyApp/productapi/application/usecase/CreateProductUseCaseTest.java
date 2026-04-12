package com.MyApp.productapi.application.usecase;

import com.MyApp.productapi.application.dto.CreateProductRequest;
import com.MyApp.productapi.application.dto.ProductResponse;
import com.MyApp.productapi.application.mapper.ProductMapper;
import com.MyApp.productapi.application.port.ProductPersistencePort;
import com.MyApp.productapi.domain.exception.DuplicateProductException;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateProductUseCaseTest {

    @Mock
    private ProductPersistencePort persistencePort;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private CreateProductUseCase useCase;

    private CreateProductRequest validRequest;
    private Product savedProduct;
    private ProductResponse expectedResponse;

    @BeforeEach
    void setUp() {
        validRequest = new CreateProductRequest(
                "Laptop Pro", "A great laptop",
                new BigDecimal("1299.99"), 50);

        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        savedProduct = new Product(id, "Laptop Pro", "A great laptop",
                new BigDecimal("1299.99"), 50, now, now, 0L);

        expectedResponse = new ProductResponse(id, "Laptop Pro", "A great laptop",
                new BigDecimal("1299.99"), 50, now, now, 0L);
    }

    @Test
    @DisplayName("name is unique → create succeeds")
    void shouldCreateWhenNameIsUnique() {
        when(persistencePort.existsByName("Laptop Pro")).thenReturn(false);
        when(persistencePort.create(any(Product.class))).thenReturn(savedProduct);
        when(productMapper.toResponse(savedProduct)).thenReturn(expectedResponse);

        ProductResponse result = useCase.execute(validRequest);

        assertNotNull(result);
        assertEquals("Laptop Pro", result.name());
        assertEquals(new BigDecimal("1299.99"), result.price());

        verify(persistencePort).create(any(Product.class));
    }

    @Test
    @DisplayName("name already exists → throws DuplicateProductException")
    void shouldThrowWhenNameExists() {
        when(persistencePort.existsByName("Laptop Pro")).thenReturn(true);

        assertThrows(DuplicateProductException.class,
                () -> useCase.execute(validRequest));

        verify(persistencePort, never()).create(any());
    }
}