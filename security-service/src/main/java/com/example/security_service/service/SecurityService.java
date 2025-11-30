package com.example.security_service.service;

import com.example.security_service.model.SecurityStatusResponse;
import com.example.security_service.model.SecurityStatusResponse.IpStatus;
import com.example.security_service.model.SecurityStatusResponse.UserStatus;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SecurityService {

    private static final long DEFAULT_BLOCK_TTL_SECONDS = 3600; // 1 час

    private final StringRedisTemplate redisTemplate;

    public SecurityService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public List<String> getSuspiciousIps() {
        Set<String> members = redisTemplate.opsForSet().members("suspicious:ips");
        if (members == null) return List.of();
        return members.stream().sorted().collect(Collectors.toList());
    }

    public List<String> getSuspiciousUsers() {
        Set<String> members = redisTemplate.opsForSet().members("suspicious:users");
        if (members == null) return List.of();
        return members.stream().sorted().collect(Collectors.toList());
    }

    public void blockIp(String ip, Long ttlSeconds) {
        long ttl = ttlSeconds != null ? ttlSeconds : DEFAULT_BLOCK_TTL_SECONDS;
        String key = "blocked:ip:" + ip;
        redisTemplate.opsForValue().set(key, "true", Duration.ofSeconds(ttl));
        redisTemplate.opsForSet().add("blocked:ips", ip);
    }

    public void blockUser(String userId, Long ttlSeconds) {
        long ttl = ttlSeconds != null ? ttlSeconds : DEFAULT_BLOCK_TTL_SECONDS;
        String key = "blocked:user:" + userId;
        redisTemplate.opsForValue().set(key, "true", Duration.ofSeconds(ttl));
        redisTemplate.opsForSet().add("blocked:users", userId);
    }

    public SecurityStatusResponse getStatus(String ip, String userId) {
        IpStatus ipStatus = null;
        UserStatus userStatus = null;

        if (ip != null && !ip.isBlank()) {
            boolean suspicious = hasKey("suspicious:ip:" + ip);
            boolean blocked = hasKey("blocked:ip:" + ip);
            Long failed = getLong("failed_logins:ip:" + ip);
            ipStatus = new IpStatus(ip, suspicious, blocked, failed);
        }

        if (userId != null && !userId.isBlank()) {
            boolean suspicious = hasKey("suspicious:user:" + userId);
            boolean blocked = hasKey("blocked:user:" + userId);
            Long failed = getLong("failed_logins:user:" + userId);
            userStatus = new UserStatus(userId, suspicious, blocked, failed);
        }

        return new SecurityStatusResponse(ipStatus, userStatus);
    }

    private boolean hasKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    private Long getLong(String key) {
        String value = redisTemplate.opsForValue().get(key);
        if (value == null) return null;
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
