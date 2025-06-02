package com.example.hrtool.service.impl;


import com.example.hrtool.dto.EmployeeProfileDto;
import com.example.hrtool.helper.EmployeePatchHelper;
import com.example.hrtool.mapper.EmployeeProfileMapper;
import com.example.hrtool.model.*;
import com.example.hrtool.model.enums.Degree;
import com.example.hrtool.model.enums.Gender;
import com.example.hrtool.model.enums.Status;
import com.example.hrtool.model.enums.SubStatus;
import com.example.hrtool.repository.*;
import com.example.hrtool.service.EmployeeProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeProfileServiceImpl implements EmployeeProfileService {

    private final EmployeeProfileRepository repository;
    private final DepartmentRepository departmentRepository;
    private final LocationRepository locationRepository;
    private final PositionRepository positionRepository;
    private final CertificationRepository certificationRepository;
    private final EmployeePatchHelper employeePatchHelper;

    @Override
    public List<EmployeeProfileDto> getAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public EmployeeProfileDto getById(Long id) {
        return repository.findById(id)
                .map(this::toDto)
                .orElse(null);
    }


//    надо короче сделать так чтобы по айди модно было получить personal data
//    @Override
    //   public EmployeeProfileDto getPersonalDataById(Long id) {
    //       return repository.findById(id).ifPresent(this::toDto);
    //  }

    @Override
    public EmployeeProfileDto create(EmployeeProfileDto dto) {
        EmployeeProfile profile = new EmployeeProfile();
        employeePatchHelper.patchEntity(profile, dto);
        return toDto(repository.save(profile));
    }


    @Override
    public EmployeeProfileDto update(Long id, EmployeeProfileDto dto) {
        EmployeeProfile existing = repository.findById(id).orElseThrow();
        employeePatchHelper.patchEntity(existing, dto);

        return toDto(repository.save(existing));
    }


    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    public List<EmployeeProfileDto> filter(String status, String role, String name) {
        return repository.filter(status, role, name).stream().map(this::toDto).collect(Collectors.toList());
    }



    private  EmployeeProfileDto toDto(EmployeeProfile entity) {
        EmployeeProfileDto dto = new EmployeeProfileDto();
        dto.setId(entity.getId());
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());
        dto.setGender(entity.getGender().name());
        dto.setBirthDate(entity.getBirthDate().toString());
        dto.setLinkedinUrl(entity.getLinkedinUrl());
        dto.setEmail(entity.getEmail());
        dto.setResidence(entity.getResidence());
        dto.setPhonePrivate(entity.getPhonePrivate());
        dto.setDegree(entity.getDegree().name());
        dto.setStatus(entity.getStatus().name());
        dto.setSubStatus(entity.getSubStatus() != null ? entity.getSubStatus().name() : null);
        dto.setDepartmentId(entity.getDepartment() != null ? entity.getDepartment().getId() : null);
        dto.setLocationId(entity.getLocation() != null ? entity.getLocation().getId() : null);
        dto.setPositionId(entity.getPosition() != null ? entity.getPosition().getId() : null);
        dto.setCreatedById(entity.getCreatedBy() != null ? entity.getCreatedBy().getId() : null);
        dto.setCertificationIds(entity.getCertifications() != null
                ? entity.getCertifications().stream().map(Certification::getId).collect(Collectors.toList())
                : null);
        return dto;
    }

    private  EmployeeProfile toEntity(
            EmployeeProfileDto dto,
            Department department,
            Location location,
            Position position,
            Set<Certification> certifications
    ) {
        EmployeeProfile entity = new EmployeeProfile();

        entity.setId(dto.getId());

        entity.setFirstName(dto.getFirstName());
        entity.setLastName(dto.getLastName());

        if (dto.getGender() != null) {
            entity.setGender(Enum.valueOf(Gender.class, dto.getGender()));
        }

        if (dto.getBirthDate() != null) {
            entity.setBirthDate(LocalDate.parse(dto.getBirthDate()));
        }

        entity.setResidence(dto.getResidence());
        entity.setPhonePrivate(dto.getPhonePrivate());

        if (dto.getDegree() != null) {
            entity.setDegree(Enum.valueOf(Degree.class, dto.getDegree()));
        }

        if (dto.getStatus() != null) {
            entity.setStatus(Enum.valueOf(Status.class, dto.getStatus()));
        }

        if (dto.getSubStatus() != null) {
            entity.setSubStatus(Enum.valueOf(SubStatus.class, dto.getSubStatus()));
        }

        entity.setDepartment(department);
        entity.setLocation(location);
        entity.setPosition(position);
        entity.setCertifications(certifications);

        return entity;
    }

}
