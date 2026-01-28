package com.example.hrtool.controller;

import com.example.hrtool.service.ProcessAbortService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/process")
@RequiredArgsConstructor
public class ProcessAbortController {

    private final ProcessAbortService abortService;

    @PostMapping("/{id}/abort")
    public ResponseEntity<?> startAbort(@PathVariable Long id, Authentication auth) {
        String role = auth.getAuthorities().stream()
                .findFirst().map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse(null);

        // userId можно взять из твоего UserDetails/JWT (как у тебя сейчас сделано)
        abortService.startAbort(id, role, null);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/abort/confirm")
    public ResponseEntity<?> confirmAbort(@PathVariable Long id, Authentication auth) {
        String role = auth.getAuthorities().stream()
                .findFirst().map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse(null);

        abortService.confirmAbort(id, role);
        return ResponseEntity.ok().build();
    }
}

