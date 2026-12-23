package com.resume.security;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 简单的登录速率限制器（基于内存，适合单机部署）
 */
@Component
public class LoginRateLimiter {

    // 每个 IP 最多 5 次尝试/分钟
    private static final int MAX_ATTEMPTS = 5;
    private static final long WINDOW_MS = 60_000;

    private final Map<String, AttemptRecord> records = new ConcurrentHashMap<>();

    /**
     * 检查是否允许此次登录尝试
     * @return true = 允许, false = 被限流
     */
    public boolean allowAttempt(String clientIp) {
        cleanExpired();
        AttemptRecord record = records.computeIfAbsent(clientIp, k -> new AttemptRecord());
        synchronized (record) {
            long now = System.currentTimeMillis();
            if (now - record.windowStart > WINDOW_MS) {
                record.windowStart = now;
                record.count = 0;
            }
            record.count++;
            return record.count <= MAX_ATTEMPTS;
        }
    }

    public int getRemainingAttempts(String clientIp) {
        AttemptRecord record = records.get(clientIp);
        if (record == null) return MAX_ATTEMPTS;
        synchronized (record) {
            if (System.currentTimeMillis() - record.windowStart > WINDOW_MS) return MAX_ATTEMPTS;
            return Math.max(0, MAX_ATTEMPTS - record.count);
        }
    }

    private void cleanExpired() {
        long now = System.currentTimeMillis();
        records.entrySet().removeIf(e -> now - e.getValue().windowStart > WINDOW_MS * 2);
    }

    private static class AttemptRecord {
        long windowStart = System.currentTimeMillis();
        int count = 0;
    }
}
