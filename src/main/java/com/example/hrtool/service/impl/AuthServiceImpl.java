package com.example.hrtool.service.impl;


import com.example.hrtool.dto.AuthRequest;
import com.example.hrtool.dto.AuthResponse;
import com.example.hrtool.dto.RegisterRequest;
import com.example.hrtool.model.SystemUser;
import com.example.hrtool.repository.SystemUserRepository;
import com.example.hrtool.security.JwtService;
import com.example.hrtool.service.AuthService;
import com.example.hrtool.service.BrokerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SystemUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    private final BrokerService brokerService;

    @Override
    public AuthResponse register(RegisterRequest request) throws IOException, TimeoutException {
        SystemUser user = new SystemUser();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setRole(request.getRole());
        user.setActive(true);

        repository.save(user);

        String token = jwtService.generateToken(toUserDetails(user));
        brokerService.sendMessage(request);
        return new AuthResponse(token, user.getFullName(), user.getRole().toString() );
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        SystemUser user = repository.findByEmail(request.getEmail()).orElseThrow();
        String token = jwtService.generateToken(toUserDetails(user));
        return new AuthResponse(token, user.getFullName(), user.getRole().toString());
    }

    @Override
    public boolean emailExists(String email) {
        return repository.findByEmail(email).isPresent();
    }

    private UserDetails toUserDetails(SystemUser user) {
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(user.getRole().name())
                .build();
    }

}
