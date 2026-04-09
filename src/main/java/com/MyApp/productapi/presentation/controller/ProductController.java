package com.MyApp.productapi.presentation.controller;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import com.MyApp.productapi.application.dto.CreateProductRequest;
import com.MyApp.productapi.application.dto.PagedResponse;
import com.MyApp.productapi.application.dto.PatchProductRequest;
import com.MyApp.productapi.application.dto.ProductResponse;
import com.MyApp.productapi.application.dto.UpdateProductRequest;
import com.MyApp.productapi.application.usecase.CreateProductUseCase;
import com.MyApp.productapi.application.usecase.DeleteProductUseCase;
import com.MyApp.productapi.application.usecase.GetProductUseCase;
import com.MyApp.productapi.application.usecase.ListProductsUseCase;
import com.MyApp.productapi.application.usecase.PatchProductUseCase;
import com.MyApp.productapi.application.usecase.UpdateProductUseCase;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.UUID;
@RestController
@RequestMapping("/api/products")
@Validated
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final GetProductUseCase getProductUseCase;
    private final ListProductsUseCase listProductsUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final PatchProductUseCase patchProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;

    public ProductController(CreateProductUseCase createProductUseCase,
                             GetProductUseCase getProductUseCase,
                             ListProductsUseCase listProductsUseCase,
                             UpdateProductUseCase updateProductUseCase,
                             PatchProductUseCase patchProductUseCase,
                             DeleteProductUseCase deleteProductUseCase) {
        this.createProductUseCase = createProductUseCase;
        this.getProductUseCase = getProductUseCase;
        this.listProductsUseCase = listProductsUseCase;
        this.updateProductUseCase = updateProductUseCase;
        this.patchProductUseCase = patchProductUseCase;
        this.deleteProductUseCase = deleteProductUseCase;
    }
    @PostMapping
    public ResponseEntity<ProductResponse> create(
            @Valid @RequestBody CreateProductRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        ProductResponse created = createProductUseCase.execute(request);
        URI location = uriBuilder.path("/api/v1/products/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(getProductUseCase.execute(id));
    }
    @GetMapping
    public ResponseEntity<PagedResponse<ProductResponse>> list(
            @RequestParam(required = false) @Min(value = 0, message = "page must be >= 0") Integer page,
            @RequestParam(required = false) @Min(value = 1, message = "size must be >= 1")
            @Max(value = 100, message = "size must be <= 100") Integer size,
            @RequestParam(required = false) String sort
    ) {
        String sortBy = null;
        String sortDirection = null;
        if (sort != null && !sort.isBlank()) {
            String[] parts = sort.split(",", 2);
            sortBy = parts[0].trim();
            if (parts.length > 1) {
                sortDirection = parts[1].trim();
            }
        }
        return ResponseEntity.ok(
                listProductsUseCase.execute(page, size, sortBy, sortDirection)
        );
    }
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProductRequest request
    ) {
        return ResponseEntity.ok(updateProductUseCase.execute(id, request));
    }
    @PatchMapping("/{id}")
    public ResponseEntity<ProductResponse> patch(
            @PathVariable UUID id,
            @Valid @RequestBody PatchProductRequest request
    ) {
        return ResponseEntity.ok(patchProductUseCase.execute(id, request));
    }
    @DeleteMapping("/{id}")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        deleteProductUseCase.execute(id);
    }
}