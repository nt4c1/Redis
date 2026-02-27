package com.redis.app.service;

import io.lettuce.core.RedisClient;
import jakarta.inject.Singleton;

@Singleton
public class FeatureFlagService {
    private final RedisClient redisClient;

    public FeatureFlagService(RedisClient redisClient) {
        this.redisClient = redisClient;
    }
    public boolean isEnabled(String feature, String userID){
        try (var connection = redisClient.connect()){
            var sync  = connection.sync();

            String global = sync.get("feature"+feature);

            if("true".equals(global)){
                return true;
            }
            String userSpecific = sync.get("feature"+feature+"user"+userID);
            return  "true".equals(userSpecific);
        }
    }

}
