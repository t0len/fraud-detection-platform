package com.example.fraud_detector_service.service;

import com.example.fraud_detector_service.model.AuthEvent;
import com.example.fraud_detector_service.model.FraudEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class FraudDetectionService {

    private static final Logger log = LoggerFactory.getLogger(FraudDetectionService.class);

    private final StringRedisTemplate redisTemplate;
    private final FraudEventProducer fraudEventProducer;

    @Value("${fraud.login.failed-threshold}")
    private int failedThreshold;

    @Value("${fraud.login.window-seconds}")
    private long windowSeconds;

    public FraudDetectionService(StringRedisTemplate redisTemplate,
                                 FraudEventProducer fraudEventProducer) {
        this.redisTemplate = redisTemplate;
        this.fraudEventProducer = fraudEventProducer;
    }

    public void processAuthEvent(AuthEvent event) {
        if (!"LOGIN_ATTEMPT".equals(event.getEventType())) {
            // можно игнорировать другие типы событий
            return;
        }

        String ip = event.getIp();
        String userId = event.getUserId();

        // интересуют только неуспешные логины
        if (event.isSuccess()) {
            log.debug("Successful login, no fraud check needed. userId={}, ip={}", userId, ip);
            return;
        }

        log.info("Processing failed login attempt: userId={}, ip={}", userId, ip);

        // считаем по IP
        long ipCount = incrementWithWindow("failed_logins:ip:" + ip);
        // считаем по userId
        long userCount = incrementWithWindow("failed_logins:user:" + userId);

        checkAndMarkSuspiciousIp(ip, ipCount);
        checkAndMarkSuspiciousUser(userId, userCount);
    }

    private long incrementWithWindow(String key) {
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            // первый инкремент — задаем TTL
            redisTemplate.expire(key, Duration.ofSeconds(windowSeconds));
        }
        return count != null ? count : 0L;
    }

    private void checkAndMarkSuspiciousIp(String ip, long ipCount) {
        if (ip == null) return;

        String flagKey = "suspicious:ip:" + ip;

        boolean alreadySuspicious = Boolean.TRUE.equals(redisTemplate.hasKey(flagKey));

        if (!alreadySuspicious && ipCount >= failedThreshold) {
            log.warn("Suspicious IP detected: {} (failedAttempts={}, window={}s)",
                    ip, ipCount, windowSeconds);

            // помечаем в Redis
            redisTemplate.opsForValue().set(flagKey, "true");
            redisTemplate.opsForSet().add("suspicious:ips", ip);

            // публикуем событие
            FraudEvent event = new FraudEvent();
            event.setEventType("FRAUD_DETECTED");
            event.setIp(ip);
            event.setReason("TOO_MANY_FAILED_LOGINS_IP");
            event.setFailedAttempts(ipCount);
            event.setTimeWindowSeconds(windowSeconds);
            event.setTimestamp(Instant.now());

            fraudEventProducer.sendFraudEvent(event);
        }
    }

    private void checkAndMarkSuspiciousUser(String userId, long userCount) {
        if (userId == null) return;

        String flagKey = "suspicious:user:" + userId;
        boolean alreadySuspicious = Boolean.TRUE.equals(redisTemplate.hasKey(flagKey));

        if (!alreadySuspicious && userCount >= failedThreshold) {
            log.warn("Suspicious user detected: {} (failedAttempts={}, window={}s)",
                    userId, userCount, windowSeconds);

            redisTemplate.opsForValue().set(flagKey, "true");
            redisTemplate.opsForSet().add("suspicious:users", userId);

            FraudEvent event = new FraudEvent();
            event.setEventType("FRAUD_DETECTED");
            event.setUserId(userId);
            event.setReason("TOO_MANY_FAILED_LOGINS_USER");
            event.setFailedAttempts(userCount);
            event.setTimeWindowSeconds(windowSeconds);
            event.setTimestamp(Instant.now());

            fraudEventProducer.sendFraudEvent(event);
        }
    }
}
