package com.example.hrtool.controller;


import com.example.hrtool.dto.AuthRequest;
import com.example.hrtool.dto.AuthResponse;
import com.example.hrtool.dto.RegisterRequest;
import com.example.hrtool.service.AuthService;
import com.example.hrtool.service.BrokerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final BrokerService brokerService;

    /*@PostMapping("/TestRabbitMQ")
    public ResponseEntity<String> testRabbitMQ(@RequestBody RegisterRequest request) throws IOException, TimeoutException {
        return ResponseEntity.ok(brokerService.sendMessage(request));
    }*/

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) throws IOException, TimeoutException {

        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}

