package com.redis.app.entity;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Serdeable
@Entity
@Table (name = "orders")
public class OrderEntity {
    @Id
    private String orderId;

    private String userId;
    private String productId;
    private String orderStatus;
    private Instant createdAt;
}
