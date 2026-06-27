package com.example.application.usecase;

import com.example.application.dto.ListProductsQuery;
import com.example.application.dto.PageResult;
import com.example.application.dto.ProductResult;
import com.example.application.port.in.ListProductsUseCase;
import com.example.application.port.out.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListProductsUseCaseImpl implements ListProductsUseCase {

    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 50;

    private final ProductRepository repository;

    @Override
    public PageResult<ProductResult> execute(ListProductsQuery query) {
        int page = Math.max(query.page(), 0);
        int size = query.size() <= 0 ? DEFAULT_SIZE : Math.min(query.size(), MAX_SIZE);

        var pageResult = repository.findActive(query.minPrice(), query.maxPrice(), page, size);

        var content = pageResult.content()
                .stream()
                .map(ProductResult::from)
                .toList();

        return new PageResult<>(
                content,
                pageResult.page(),
                pageResult.size(),
                pageResult.totalElements(),
                pageResult.totalPages()
        );
    }
}
