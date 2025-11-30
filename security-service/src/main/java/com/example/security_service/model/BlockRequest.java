package com.example.security_service.model;

import jakarta.validation.constraints.NotBlank;

public class BlockRequest {

    @NotBlank
    private String value;       // ip или userId

    // опциональный TTL в секундах (если не передан, возьмём дефолт, например 3600)
    private Long ttlSeconds;

    public BlockRequest() {
    }

    public BlockRequest(String value, Long ttlSeconds) {
        this.value = value;
        this.ttlSeconds = ttlSeconds;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Long getTtlSeconds() {
        return ttlSeconds;
    }

    public void setTtlSeconds(Long ttlSeconds) {
        this.ttlSeconds = ttlSeconds;
    }
}
