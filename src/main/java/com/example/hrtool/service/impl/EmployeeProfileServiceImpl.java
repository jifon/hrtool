package com.example.hrtool.service.impl;


import com.example.hrtool.dto.EmployeeProfileDto;
import com.example.hrtool.mapper.EmployeeProfileMapper;
import com.example.hrtool.model.*;
import com.example.hrtool.repository.*;
import com.example.hrtool.service.EmployeeProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeProfileServiceImpl implements EmployeeProfileService {

    private final EmployeeProfileRepository repository;
    private final DepartmentRepository departmentRepository;
    private final LocationRepository locationRepository;
    private final PositionRepository positionRepository;
    private final CertificationRepository certificationRepository;

    @Override
    public List<EmployeeProfileDto> getAll() {
        return repository.findAll().stream()
                .map(EmployeeProfileMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public EmployeeProfileDto getById(Long id) {
        return repository.findById(id)
                .map(EmployeeProfileMapper::toDto)
                .orElse(null);
    }


    @Override
    public EmployeeProfileDto create(EmployeeProfileDto dto) {
        EmployeeProfile profile = EmployeeProfileMapper.toEntity(
                dto,
                departmentRepository.findById(dto.getDepartmentId()).orElse(null),
                locationRepository.findById(dto.getLocationId()).orElse(null),
                positionRepository.findById(dto.getPositionId()).orElse(null),
                dto.getCertificationIds() != null
                        ? new HashSet<>(certificationRepository.findAllById(dto.getCertificationIds()))
                        : new HashSet<>()
        );

        return EmployeeProfileMapper.toDto(repository.save(profile));
    }


    @Override
    public EmployeeProfileDto update(Long id, EmployeeProfileDto dto) {
        EmployeeProfile profile = EmployeeProfileMapper.toEntity(
                dto,
                departmentRepository.findById(dto.getDepartmentId()).orElse(null),
                locationRepository.findById(dto.getLocationId()).orElse(null),
                positionRepository.findById(dto.getPositionId()).orElse(null),
                dto.getCertificationIds() != null
                        ? new HashSet<>(certificationRepository.findAllById(dto.getCertificationIds()))
                        : new HashSet<>()
        );
        profile.setId(id);
        return EmployeeProfileMapper.toDto(repository.save(profile));
    }


    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    public List<EmployeeProfileDto> filter(String status, String role, String name) {
        return repository.filter(status, role, name).stream().map(EmployeeProfileMapper::toDto).collect(Collectors.toList());
    }





}
