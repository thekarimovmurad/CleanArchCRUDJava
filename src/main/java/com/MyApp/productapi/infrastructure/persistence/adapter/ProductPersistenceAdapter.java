package com.MyApp.productapi.infrastructure.persistence.adapter;

import com.MyApp.productapi.application.port.ProductPersistencePort;
import com.MyApp.productapi.domain.model.Product;
import com.MyApp.productapi.infrastructure.persistence.entity.ProductJpaEntity;
import com.MyApp.productapi.infrastructure.persistence.mapper.ProductEntityMapper;
import com.MyApp.productapi.infrastructure.persistence.repository.ProductJpaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ProductPersistenceAdapter implements ProductPersistencePort {

    private final ProductJpaRepository jpaRepository;
    private final ProductEntityMapper mapper;

    @PersistenceContext
    private EntityManager entityManager;

    public ProductPersistenceAdapter(ProductJpaRepository jpaRepository,
                                     ProductEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Product create(Product product) {
        ProductJpaEntity entity = mapper.toJpaEntity(product);
        entity.setVersion(null);
        entityManager.persist(entity);
        entityManager.flush();
        return mapper.toDomain(entity);
    }

    @Override
    public Product update(Product product) {
        ProductJpaEntity managed = entityManager.find(ProductJpaEntity.class, product.getId());
        if (managed == null) {
            throw new IllegalStateException("Entity not found for update: " + product.getId());
        }
        managed.setName(product.getName());
        managed.setDescription(product.getDescription());
        managed.setPrice(product.getPrice());
        managed.setQuantity(product.getQuantity());
        managed.setUpdatedAt(product.getUpdatedAt());
        entityManager.flush();
        return mapper.toDomain(managed);
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Product> findAll(int offset, int size, String sortBy, String sortDirection) {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDirection)
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(offset / size, size, Sort.by(direction, sortBy));
        return mapper.toDomainList(jpaRepository.findAll(pageable).getContent());
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByName(String name) {
        return jpaRepository.existsByName(name);
    }

    @Override
    public boolean existsByNameAndIdNot(String name, UUID id) {
        return jpaRepository.existsByNameAndIdNot(name, id);
    }
}