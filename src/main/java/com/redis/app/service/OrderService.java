package com.redis.app.service;

import com.redis.app.dto.OrderDTO;
import com.redis.app.entity.OrderEntity;
import com.redis.app.exception.InvalidOtpException;
import com.redis.app.mapper.Mapper;
import com.redis.app.repository.OrderRepository;
import com.redis.app.util.RedisUtil;
import jakarta.inject.Singleton;

import java.time.Instant;

@Singleton
public class OrderService {

    private final OrderRepository orderRepository;
    private final RedisUtil redisUtil;
    private final PubSubService pubSubService;
    private final Mapper mapper;

    public OrderService(OrderRepository orderRepository,
                        RedisUtil redisUtil,
                        PubSubService pubSubService, Mapper mapper) {
        this.orderRepository = orderRepository;
        this.redisUtil = redisUtil;
        this.pubSubService = pubSubService;
        this.mapper = mapper;
    }

    public OrderDTO placeOrder(String userId, String productId) {

        validateSession(userId);

        String id = String.valueOf((long)(Math.random()*1_000_000));

        OrderEntity entity = new OrderEntity();
        entity.setOrderId(id);
        entity.setUserId(userId);
        entity.setProductId(productId);
        entity.setOrderStatus("PLACED");
        entity.setCreatedAt(Instant.now());

        orderRepository.save(entity);

        pubSubService.publish("ORDER:" + id);

        return mapper.mapODTO(entity);
    }

    private void validateSession(String userId) {
        if (!redisUtil.exists("session:" + userId)) {
            throw new InvalidOtpException("Invalid session");
        }
    }
}