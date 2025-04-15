package com.example.hrtool.service.impl;

import com.example.hrtool.dto.*;
import com.example.hrtool.model.*;
import com.example.hrtool.repository.*;
import com.example.hrtool.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SoftwareToolServiceImpl implements SoftwareToolService {
    private final SoftwareToolRepository repository;

    public List<SoftwareToolDto> getAll() {
        return repository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }
    public SoftwareToolDto create(SoftwareToolDto dto) {
        return toDto(repository.save(toEntity(dto)));
    }
    public SoftwareToolDto update(Long id, SoftwareToolDto dto) {
        SoftwareTool s = toEntity(dto);
        s.setId(id);
        return toDto(repository.save(s));
    }
    public void delete(Long id) {
        repository.deleteById(id);
    }
    private SoftwareToolDto toDto(SoftwareTool s) {
        SoftwareToolDto dto = new SoftwareToolDto();
        dto.setId(s.getId());
        dto.setName(s.getName());
        dto.setCategory(s.getCategory());
        return dto;
    }
    private SoftwareTool toEntity(SoftwareToolDto dto) {
        SoftwareTool s = new SoftwareTool();
        s.setName(dto.getName());
        s.setCategory(dto.getCategory());
        return s;
    }
}
