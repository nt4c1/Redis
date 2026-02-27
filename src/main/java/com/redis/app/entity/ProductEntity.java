package com.redis.app.entity;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Serdeable
@Entity
@Table (name = "Product")
public class ProductEntity {
    @Id
    private String id;

    private String productName;
    private double price;
}
