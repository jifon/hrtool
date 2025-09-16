package com.example.hrtool.service.impl;

import com.example.hrtool.dto.SystemUserDto;
import com.example.hrtool.dto.UserNameEmailDto;
import com.example.hrtool.repository.SystemUserRepository;
import com.example.hrtool.service.SystemUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SystemUserServiceImpl implements SystemUserService {

    private final SystemUserRepository repository;


    @Override
    public Optional<UserNameEmailDto> getUserNameAndEmail(Long id) {
        return repository.findById(id)
                .map(user -> new UserNameEmailDto(user.getFullName(), user.getEmail()));
    }

    @Override
    public List<SystemUserDto> getAllUsers() {
        return repository.findAll().stream()
                .map(user -> new SystemUserDto(
                        user.getId(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getRole().name()
                ))
                .toList();
    }

}
