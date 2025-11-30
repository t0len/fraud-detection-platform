package com.example.auth_service_fraud.service;

import com.example.auth_service_fraud.model.AuthEvent;
import com.example.auth_service_fraud.model.LoginRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuthService {

    private final AuthEventProducer authEventProducer;
    private final StringRedisTemplate redisTemplate;


    private static final String VALID_PASSWORD = "secret123";

    public AuthService(AuthEventProducer authEventProducer,
                       StringRedisTemplate redisTemplate) {
        this.authEventProducer = authEventProducer;
        this.redisTemplate = redisTemplate;
    }

    public AuthResult login(LoginRequest request, String userAgent) {

        if (isBlocked(request.getIp(), request.getUserId())) {
            AuthEvent event = buildEvent(request, false, userAgent);
            authEventProducer.sendAuthEvent(event);
            return new AuthResult(false, "BLOCKED");
        }


        boolean success = VALID_PASSWORD.equals(request.getPassword());


        AuthEvent event = buildEvent(request, success, userAgent);
        authEventProducer.sendAuthEvent(event);

        // 4. Ответ клиенту
        if (success) {
            return new AuthResult(true, "OK");
        } else {
            return new AuthResult(false, "INVALID_CREDENTIALS");
        }
    }

    private boolean isBlocked(String ip, String userId) {
        String ipKey = "blocked:ip:" + ip;
        String userKey = "blocked:user:" + userId;

        Boolean ipBlocked = redisTemplate.hasKey(ipKey);
        Boolean userBlocked = redisTemplate.hasKey(userKey);

        return Boolean.TRUE.equals(ipBlocked) || Boolean.TRUE.equals(userBlocked);
    }

    private AuthEvent buildEvent(LoginRequest request, boolean success, String userAgent) {
        AuthEvent event = new AuthEvent();
        event.setEventType("LOGIN_ATTEMPT");
        event.setUserId(request.getUserId());
        event.setIp(request.getIp());
        event.setSuccess(success);
        event.setUserAgent(userAgent);
        event.setTimestamp(Instant.now());
        return event;
    }

    public static class AuthResult {
        private boolean success;
        private String reason;

        public AuthResult(boolean success, String reason) {
            this.success = success;
            this.reason = reason;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getReason() {
            return reason;
        }
    }
}
