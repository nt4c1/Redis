package com.redis.app.dto;

public record ProductDTO(
        String id,
        String productName,
        double price
) {
}
