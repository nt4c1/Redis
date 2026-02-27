package com.redis.app.mapper;

import com.redis.app.dto.OrderDTO;
import com.redis.app.entity.OrderEntity;
import com.redis.app.entity.ProductEntity;
import com.redis.app.proto.ProductResponse;
import jakarta.inject.Singleton;


    @Singleton
    public class Mapper {

        public ProductResponse mapPR(ProductEntity e) {
            return ProductResponse.newBuilder()
                    .setProductId(e.getId())
                    .setName(e.getProductName())
                    .setPrice(e.getPrice())
                    .build();
        }

        public OrderDTO mapODTO(OrderEntity e) {
            return new OrderDTO(
                    e.getOrderId(),
                    e.getUserId(),
                    e.getProductId(),
                    e.getOrderStatus(),
                    e.getCreatedAt()
            );
        }
    }
