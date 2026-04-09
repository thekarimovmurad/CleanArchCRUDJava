package com.MyApp.productapi.infrastructure.persistence.mapper;

import com.MyApp.productapi.domain.model.Product;
import com.MyApp.productapi.infrastructure.persistence.entity.ProductJpaEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductEntityMapper {

    ProductJpaEntity toJpaEntity(Product product);

    Product toDomain(ProductJpaEntity entity);

    List<Product> toDomainList(List<ProductJpaEntity> entities);
}