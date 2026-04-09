package com.MyApp.productapi.application.usecase;

import com.MyApp.productapi.application.dto.PagedResponse;
import com.MyApp.productapi.application.dto.ProductResponse;
import com.MyApp.productapi.application.mapper.ProductMapper;
import com.MyApp.productapi.application.port.ProductPersistencePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class ListProductsUseCase {

    private static final Logger log = LoggerFactory.getLogger(ListProductsUseCase.class);

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 100;
    private static final String DEFAULT_SORT_BY = "createdAt";
    private static final String DEFAULT_SORT_DIR = "desc";
    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("name", "price", "quantity", "createdAt", "updatedAt");

    private final ProductPersistencePort persistencePort;
    private final ProductMapper productMapper;

    public ListProductsUseCase(ProductPersistencePort persistencePort,
                               ProductMapper productMapper) {
        this.persistencePort = persistencePort;
        this.productMapper = productMapper;
    }

    @Transactional(readOnly = true)
    public PagedResponse<ProductResponse> execute(Integer page, Integer size,
                                                  String sortBy, String sortDirection) {
        int actualPage = (page != null && page >= 0) ? page : DEFAULT_PAGE;
        int actualSize = (size != null && size > 0) ? Math.min(size, MAX_SIZE) : DEFAULT_SIZE;
        String actualSortBy = (sortBy != null && ALLOWED_SORT_FIELDS.contains(sortBy))
                ? sortBy : DEFAULT_SORT_BY;
        String actualSortDir = "asc".equalsIgnoreCase(sortDirection) ? "asc" : DEFAULT_SORT_DIR;

        log.info("Listing products — page={}, size={}, sortBy={}, dir={}",
                actualPage, actualSize, actualSortBy, actualSortDir);

        int offset = actualPage * actualSize;
        List<ProductResponse> products = productMapper.toResponseList(
                persistencePort.findAll(offset, actualSize, actualSortBy, actualSortDir)
        );
        long total = persistencePort.count();

        return PagedResponse.of(products, actualPage, actualSize, total);
    }
}