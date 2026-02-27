package com.redis.app.service;

import io.lettuce.core.RedisClient;
import jakarta.inject.Singleton;

@Singleton
public class PubSubService {
    private final RedisClient redisClient;
    public PubSubService(RedisClient redisClient) {
        this.redisClient = redisClient;
    }

    public void publish(String message) {
        try (var conn =  redisClient.connect()) {
            var sync = conn.sync();
            sync.publish("notifications", message);
        }
    }
    public void subscribe(String... userIDs) {
        try (var conn =  redisClient.connect()) {
            System.out.println("Received "+userIDs.length+" subscribed users");
        }
    }

}
