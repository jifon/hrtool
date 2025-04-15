package com.example.hrtool.service;


import com.example.hrtool.dto.AccessDataDto;

import java.util.List;

public interface AccessDataService {
    List<AccessDataDto> getAll();
    AccessDataDto getById(Long id);
    AccessDataDto create(AccessDataDto dto);
    AccessDataDto update(Long id, AccessDataDto dto);
    void delete(Long id);
}
