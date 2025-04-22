package com.example.hrtool.service;

import com.example.hrtool.dto.AuthRequest;
import com.example.hrtool.dto.AuthResponse;
import com.example.hrtool.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(AuthRequest request);
    boolean emailExists(String email);
}
