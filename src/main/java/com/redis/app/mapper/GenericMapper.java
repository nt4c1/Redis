package com.redis.app.mapper;

import com.redis.app.entity.PaginatedResult;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Slice;
import jakarta.inject.Singleton;

@Singleton
public class GenericMapper {
    public <T>PaginatedResult<T> fromPage(Page<T> page) {
        return new PaginatedResult<>(
                page.getContent(),
                page.getTotalSize(),
                page.getTotalPages(),
                page.getPageNumber(),
                page.getSize(),
                page.hasNext()
        );
    }

    public <T>PaginatedResult<T> fromSlice(Slice<T> slice) {
        return new PaginatedResult<>(
                slice.getContent(),
                0,
                0,
                slice.getPageNumber(),
                slice.getSize(),
                slice.hasNext()
        );

    }


}
