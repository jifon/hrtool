package com.example.hrtool.controller;

import com.example.hrtool.dto.UserNameEmailDto;
import com.example.hrtool.service.SystemUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system-users")
@RequiredArgsConstructor
public class SystemUserController {
    private final SystemUserService service;

    @GetMapping("/{id}")
    public ResponseEntity<UserNameEmailDto> getNameAndEmail(@PathVariable Long id) {
        return service.getUserNameAndEmail(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
