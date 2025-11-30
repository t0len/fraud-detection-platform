package com.example.auth_service_fraud.controller;

import com.example.auth_service_fraud.model.LoginRequest;
import com.example.auth_service_fraud.service.AuthService;
import com.example.auth_service_fraud.service.AuthService.AuthResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                               HttpServletRequest httpRequest) {
        // можно брать user-agent из заголовка
        String userAgent = httpRequest.getHeader("User-Agent");

        AuthResult result = authService.login(request, userAgent);

        LoginResponse response = new LoginResponse(
                result.isSuccess(),
                result.getReason()
        );

        if (result.isSuccess()) {
            return ResponseEntity.ok(response);
        } else if ("BLOCKED".equals(result.getReason())) {
            return ResponseEntity.status(403).body(response);
        } else {
            return ResponseEntity.status(401).body(response);
        }
    }

    public static class LoginResponse {
        private boolean success;
        private String reason;

        public LoginResponse(boolean success, String reason) {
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
