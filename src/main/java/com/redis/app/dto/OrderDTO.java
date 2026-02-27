package com.redis.app.dto;

public record OrderDTO(
        String orderId,
        String userId,
        String productId,
        String orderStatus,
        java.time.Instant createdAt

) {
}
