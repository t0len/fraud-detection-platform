package com.example.auth_service_fraud.model;

import java.time.Instant;

public class AuthEvent {

    private String eventType;   // LOGIN_ATTEMPT
    private String userId;
    private String ip;
    private boolean success;
    private String userAgent;
    private Instant timestamp;

    public AuthEvent() {
    }

    public AuthEvent(String eventType, String userId, String ip,
                     boolean success, String userAgent, Instant timestamp) {
        this.eventType = eventType;
        this.userId = userId;
        this.ip = ip;
        this.success = success;
        this.userAgent = userAgent;
        this.timestamp = timestamp;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}