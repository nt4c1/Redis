package com.redis.app.entity;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Serdeable
@Entity
@Table(name = "Users")
public class UserEntity {
    @Id
    private String id;

    private String username;
    private String password;
    private String email;
    private String phone;
}
