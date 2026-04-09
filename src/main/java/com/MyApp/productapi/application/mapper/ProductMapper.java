package com.MyApp.productapi.application.mapper;

import com.MyApp.productapi.application.dto.ProductResponse;
import com.MyApp.productapi.domain.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductMapper INSTANCE = Mappers.getMapper(ProductMapper.class);

    ProductResponse toResponse(Product product);

    List<ProductResponse> toResponseList(List<Product> products);
}