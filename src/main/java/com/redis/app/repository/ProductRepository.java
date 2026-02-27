package com.redis.app.repository;

import com.redis.app.entity.ProductEntity;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.Slice;
import io.micronaut.data.repository.PageableRepository;


@Repository
public interface ProductRepository extends PageableRepository<ProductEntity, String> {
    Slice<ProductEntity> findSlice(Pageable pageable);
}
