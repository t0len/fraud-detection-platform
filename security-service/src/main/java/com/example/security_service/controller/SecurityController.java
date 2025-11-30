package com.example.security_service.controller;

import com.example.security_service.model.BlockRequest;
import com.example.security_service.model.SecurityStatusResponse;
import com.example.security_service.service.SecurityService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/security")
public class SecurityController {

    private final SecurityService securityService;

    public SecurityController(SecurityService securityService) {
        this.securityService = securityService;
    }

    /**
     * Список подозрительных IP (из множества suspicious:ips).
     */
    @GetMapping("/suspicious-ips")
    public ResponseEntity<List<String>> getSuspiciousIps() {
        return ResponseEntity.ok(securityService.getSuspiciousIps());
    }

    /**
     * Список подозрительных пользователей (из множества suspicious:users).
     */
    @GetMapping("/suspicious-users")
    public ResponseEntity<List<String>> getSuspiciousUsers() {
        return ResponseEntity.ok(securityService.getSuspiciousUsers());
    }

    /**
     * Заблокировать IP (добавить ключ blocked:ip:{ip} и в множество blocked:ips).
     */
    @PostMapping("/block-ip")
    public ResponseEntity<String> blockIp(@Valid @RequestBody BlockRequest request) {
        securityService.blockIp(request.getValue(), request.getTtlSeconds());
        return ResponseEntity.ok("IP blocked: " + request.getValue());
    }

    /**
     * Заблокировать пользователя (blocked:user:{userId}, blocked:users).
     */
    @PostMapping("/block-user")
    public ResponseEntity<String> blockUser(@Valid @RequestBody BlockRequest request) {
        securityService.blockUser(request.getValue(), request.getTtlSeconds());
        return ResponseEntity.ok("User blocked: " + request.getValue());
    }

    /**
     * Проверить статус IP / userId.
     * Например: GET /security/status?ip=1.2.3.4&userId=user1
     */
    @GetMapping("/status")
    public ResponseEntity<SecurityStatusResponse> getStatus(
            @RequestParam(required = false) String ip,
            @RequestParam(required = false) String userId
    ) {
        if ((ip == null || ip.isBlank()) && (userId == null || userId.isBlank())) {
            return ResponseEntity.badRequest().build();
        }
        SecurityStatusResponse status = securityService.getStatus(ip, userId);
        return ResponseEntity.ok(status);
    }
}