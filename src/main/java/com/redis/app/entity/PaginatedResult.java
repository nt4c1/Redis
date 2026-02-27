package com.redis.app.entity;

import io.micronaut.serde.annotation.Serdeable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Serdeable
@NoArgsConstructor
@AllArgsConstructor
public class PaginatedResult<T> {

    private List<T> content ;
    private long totalElements;
    private long totalPages;
    private int currentPage;
    private int pageSize;

    boolean hasNext;

}
