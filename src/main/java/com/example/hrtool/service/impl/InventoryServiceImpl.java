package com.example.hrtool.service.impl;


import com.example.hrtool.dto.InventoryDto;
import com.example.hrtool.model.Inventory;
import com.example.hrtool.repository.InventoryRepository;
import com.example.hrtool.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository repository;

    @Override
    public List<InventoryDto> getAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public InventoryDto getById(Long id) {
        return repository.findById(id)
                .map(this::toDto)
                .orElse(null);
    }

    @Override
    public InventoryDto create(InventoryDto dto) {
        return toDto(repository.save(toEntity(dto)));
    }

    @Override
    public InventoryDto update(Long id, InventoryDto dto) {
        Inventory entity = toEntity(dto);
        entity.setId(id);
        return toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    private InventoryDto toDto(Inventory entity) {
        InventoryDto dto = new InventoryDto();
        dto.setId(entity.getId());
        dto.setEmployeeId(entity.getEmployee().getId());
        dto.setCommunication(entity.getCommunication());
        dto.setHardware(entity.getHardware());
        dto.setSoftware(entity.getSoftware());
        return dto;
    }

    private Inventory toEntity(InventoryDto dto) {
        Inventory entity = new Inventory();
        entity.setId(dto.getId());
        entity.setCommunication(dto.getCommunication());
        entity.setHardware(dto.getHardware());
        entity.setSoftware(dto.getSoftware());
        // для employee можно добавить employeeRepository при необходимости
        return entity;
    }
}
