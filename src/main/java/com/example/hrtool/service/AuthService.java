package com.example.hrtool.service;

import com.example.hrtool.dto.AuthRequest;
import com.example.hrtool.dto.AuthResponse;
import com.example.hrtool.dto.RegisterRequest;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

public interface AuthService {
    AuthResponse register(RegisterRequest request) throws IOException, TimeoutException;
    AuthResponse login(AuthRequest request);
    boolean emailExists(String email);
}
