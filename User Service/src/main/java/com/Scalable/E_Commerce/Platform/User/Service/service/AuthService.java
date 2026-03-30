package com.Scalable.E_Commerce.Platform.User.Service.service;

import com.Scalable.E_Commerce.Platform.User.Service.dto.AuthRequest;
import com.Scalable.E_Commerce.Platform.User.Service.dto.AuthResponse;
import com.Scalable.E_Commerce.Platform.User.Service.entity.Users;
import com.Scalable.E_Commerce.Platform.User.Service.repository.UserRepository;
import com.Scalable.E_Commerce.Platform.User.Service.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponse register(AuthRequest request) {
        Users user = new Users();
        user.setUserName(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole() != null ? request.getRole() : "USER");
        userRepository.save(user);
        String token = jwtUtil.generateToken(user.getUserName(), user.getRole());
        return new AuthResponse(token, user.getUserName(), user.getRole());
    }

    public AuthResponse login(AuthRequest request) {
        Users user = userRepository.findByUserName(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        String token = jwtUtil.generateToken(user.getUserName(), user.getRole());
        return new AuthResponse(token, user.getUserName(), user.getRole());
    }
}
