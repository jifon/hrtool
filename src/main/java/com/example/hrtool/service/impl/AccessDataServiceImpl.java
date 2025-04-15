package com.example.hrtool.service.impl;


import com.example.hrtool.dto.AccessDataDto;
import com.example.hrtool.service.AccessDataService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccessDataServiceImpl implements AccessDataService {
    @Override
    public List<AccessDataDto> getAll() {
        return List.of();
    }

    @Override
    public AccessDataDto getById(Long id) {
        return null;
    }

    @Override
    public AccessDataDto create(AccessDataDto dto) {
        return null;
    }

    @Override
    public AccessDataDto update(Long id, AccessDataDto dto) {
        return null;
    }

    @Override
    public void delete(Long id) {

    }
    // реализуй здесь методы интерфейса
}

