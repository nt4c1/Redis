package com.redis.app.repository;

import com.redis.app.entity.OrderEntity;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.repository.PageableRepository;

@Repository
public interface OrderRepository extends PageableRepository<OrderEntity, String> {
}
