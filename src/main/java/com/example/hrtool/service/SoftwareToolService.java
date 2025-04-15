package com.example.hrtool.service;

import com.example.hrtool.dto.SoftwareToolDto;

import java.util.List;

public interface SoftwareToolService {
    List<SoftwareToolDto> getAll();
    SoftwareToolDto create(SoftwareToolDto dto);
    SoftwareToolDto update(Long id, SoftwareToolDto dto);
    void delete(Long id);
}
