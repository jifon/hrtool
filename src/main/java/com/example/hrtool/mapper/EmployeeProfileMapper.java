package com.example.hrtool.mapper;


import com.example.hrtool.dto.EmployeeProfileDto;
import com.example.hrtool.model.*;
import com.example.hrtool.model.enums.Degree;
import com.example.hrtool.model.enums.Gender;
import com.example.hrtool.model.enums.Status;
import com.example.hrtool.model.enums.SubStatus;
import org.mapstruct.Mapper;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;


@Mapper(componentModel = "spring")
public interface EmployeeProfileMapper {
    public static EmployeeProfileDto toDto(EmployeeProfile entity) {
        EmployeeProfileDto dto = new EmployeeProfileDto();
        dto.setId(entity.getId());
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());
        dto.setGender(entity.getGender().name());
        dto.setBirthDate(entity.getBirthDate().toString());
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

    public static EmployeeProfile toEntity(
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
