package com.Scalable.E_Commerce.Platform.User.Service.controller;

import com.Scalable.E_Commerce.Platform.User.Service.dto.AuthRequest;
import com.Scalable.E_Commerce.Platform.User.Service.dto.AuthResponse;
import com.Scalable.E_Commerce.Platform.User.Service.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
