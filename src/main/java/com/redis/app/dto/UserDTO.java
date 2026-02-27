package com.redis.app.dto;

public record UserDTO(
        String id,
        String username,
        String password,
        String email,
        String phone
) {}
