package com.redis.app.service;

import com.redis.app.util.RedisUtil;
import jakarta.inject.Singleton;

@Singleton
public class OtpService {

    private final RedisUtil redisUtil;

    public OtpService(RedisUtil redisUtil) {
        this.redisUtil = redisUtil;
    }

    public String generate(String userId) {

        String otp = String.valueOf((int)(Math.random()*900000)+100000);

        redisUtil.set("otp:" + userId, otp, 300);
        redisUtil.delete("otp:attempt:" + userId);

        return otp;
    }

    public boolean verify(String userId, String otp) {

        String stored = redisUtil.get("otp:" + userId, String.class);

        if (stored == null) return false;

        if (!stored.equals(otp)) {

            Long attempt =
                    redisUtil.increment("otp:attempt:" + userId, 300);

            if (attempt >= 3) {
                redisUtil.set("otp:block:" + userId,
                        "blocked", 600);
            }
            return false;
        }

        redisUtil.delete("otp:" + userId);
        redisUtil.set("session:" + userId, "active", 3600);

        return true;
    }
}