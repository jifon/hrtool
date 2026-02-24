package com.example.hrtool.controller;


import com.example.hrtool.dto.AuthRequest;
import com.example.hrtool.dto.ExternalAuthResponse;
import com.example.hrtool.dto.InternalAuthResponse;
import com.example.hrtool.dto.RegisterRequest;
import com.example.hrtool.payload.BaseResponse;
import com.example.hrtool.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Value("${hrtool.refreshToken.maxAge}")
    private int maxAge;

    @PostMapping("/register")
    public ResponseEntity<ExternalAuthResponse> register(@RequestBody RegisterRequest request) {

        System.out.println("auth/register called");

        try{
            InternalAuthResponse authresponse = authService.register(request);

            ExternalAuthResponse externalAuthResponse = new ExternalAuthResponse("", "", "");
            externalAuthResponse.setFullName(authresponse.getFullName());
            externalAuthResponse.setRole(authresponse.getRole());
            externalAuthResponse.setAccessToken(authresponse.getAccessToken());

            ResponseCookie cookie = ResponseCookie
                    .from("refreshToken", authresponse.getRefreshToken())
                    .path("/auth/refresh")
                    .maxAge(maxAge)
                    .httpOnly(true)
                    .secure(true)
                    .sameSite("Strict")
                    .build();

            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(externalAuthResponse);
        }catch (Exception e){
            e.printStackTrace();
            ExternalAuthResponse res = new ExternalAuthResponse("", "", "");
            return ResponseEntity.badRequest().body(res);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ExternalAuthResponse> login(@RequestBody AuthRequest request) {

        Error err = new Error("auth/login called");

        err.printStackTrace();
        if(!err.equals("test")){
            throw err;
        }


        System.out.println("auth/login called");
        try{
            InternalAuthResponse authresponse = authService.login(request);

            ExternalAuthResponse externalAuthResponse = new ExternalAuthResponse("", "", "");
            externalAuthResponse.setFullName(authresponse.getFullName());
            externalAuthResponse.setRole(authresponse.getRole());
            externalAuthResponse.setAccessToken(authresponse.getAccessToken());

            ResponseCookie cookie = ResponseCookie
                    .from("refreshToken", authresponse.getRefreshToken())
                    .path("/auth/refresh")
                    .maxAge(maxAge)
                    .httpOnly(true)
                    .secure(false) //should be true when deploying
                    .sameSite("Strict")
                    .build();

            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(externalAuthResponse);
        }catch (Exception e){
            e.printStackTrace();
            ExternalAuthResponse res = new ExternalAuthResponse("", "", "");
            return ResponseEntity.badRequest().body(res);
        }
    }

    @GetMapping("/refresh")
    public BaseResponse<String> refresh(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if(cookies == null){
            return new BaseResponse<>(false, "no refreshToken", null);
        }
        Cookie refreshToken = Arrays.stream(cookies).filter(cookie -> cookie.getName().equals("refreshToken")).findFirst().orElse(null);
        if(refreshToken == null || refreshToken.getValue() == null){
            System.out.println(cookies);
            return new BaseResponse<>(false, "no refreshToken", null);
        }
        return new BaseResponse<>(true, "new AccessToken", authService.refresh(refreshToken.getValue()));
    }
}

