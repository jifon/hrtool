package com.example.hrtool.service.impl;


import com.example.hrtool.dto.AuthRequest;
import com.example.hrtool.dto.AuthResponse;
import com.example.hrtool.dto.RegisterRequest;
import com.example.hrtool.dto.RegisterRequestWithId;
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

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SystemUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    private final BrokerService brokerService;

    private final SystemUserRepository systemUserRepository;

    @Override
    public AuthResponse register(RegisterRequest request){
        SystemUser user = new SystemUser();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setRole(request.getRole());
        user.setActive(true);

        RegisterRequestWithId requestWithId = new RegisterRequestWithId();
        requestWithId.setEmail(request.getEmail());
        requestWithId.setFullName(request.getFullName());
        requestWithId.setRole(request.getRole());
        requestWithId.setPassword(passwordEncoder.encode(request.getPassword()));

        user = repository.save(user);

        String token = jwtService.generateToken(toUserDetails(user), user.getId());
        requestWithId.setId(user.getId());
        brokerService.publishNewAccount(requestWithId);
        return new AuthResponse(token, user.getFullName(), user.getRole().toString() );
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        if(!systemUserRepository.existsBy()){
            RegisterRequest req = new RegisterRequest();
            req.setEmail(request.getEmail());
            req.setPassword(request.getPassword());
            req.setRole(SystemUser.Role.ADMIN);
            req.setFullName("PlatzhalterName");
            register(req);
        }

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        SystemUser user = repository.findByEmail(request.getEmail()).orElseThrow();
        String token = jwtService.generateToken(toUserDetails(user), user.getId());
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
