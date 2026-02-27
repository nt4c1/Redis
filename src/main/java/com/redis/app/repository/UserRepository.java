package com.redis.app.repository;

import com.redis.app.entity.UserEntity;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.repository.PageableRepository;

@Repository
public interface UserRepository extends PageableRepository<UserEntity, String> {
}
