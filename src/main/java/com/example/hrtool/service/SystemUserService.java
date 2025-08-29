package com.example.hrtool.service;

import com.example.hrtool.dto.UserNameEmailDto;
import com.example.hrtool.repository.SystemUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

public interface SystemUserService {
    Optional<UserNameEmailDto> getUserNameAndEmail(Long id);
}

