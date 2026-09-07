package com.sipantau.sipantau_api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sipantau.sipantau_api.dto.LoginRequest;
import com.sipantau.sipantau_api.dto.LoginResponse;
import com.sipantau.sipantau_api.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
        @RequestBody LoginRequest request) {

        LoginResponse response = authService.login(request);

        if (response == null) {
            return ResponseEntity.badRequest().body(
                "Username atau password Anda salah");
        }

        return ResponseEntity.ok(response);
    }
}