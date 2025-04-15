package com.example.hrtool.service;


import com.example.hrtool.dto.NamedEntityDto;
import com.example.hrtool.dto.SoftwareToolDto;
import java.util.List;

public interface PositionService {
    List<NamedEntityDto> getAll();
    NamedEntityDto create(NamedEntityDto dto);
    NamedEntityDto update(Long id, NamedEntityDto dto);
    void delete(Long id);
}
