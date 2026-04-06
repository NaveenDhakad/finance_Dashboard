package com.finance.dashboard.controllers;

import com.finance.dashboard.dtos.request.LoginRequest;
import com.finance.dashboard.dtos.response.ApiResponse;
import com.finance.dashboard.dtos.response.AuthResponse;
import com.finance.dashboard.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse authResponse = authService.login(request);
        ApiResponse<AuthResponse> res = ApiResponse.success("Login successful", authResponse, HttpStatus.OK.value());
        return ResponseEntity.ok(res);
    }
}
