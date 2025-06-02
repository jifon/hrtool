package com.example.hrtool.helper;


import com.example.hrtool.dto.EmployeeProfileDto;
import com.example.hrtool.model.EmployeeProfile;
import com.example.hrtool.model.enums.Degree;
import com.example.hrtool.model.enums.Gender;
import com.example.hrtool.model.enums.Status;
import com.example.hrtool.model.enums.SubStatus;
import com.example.hrtool.repository.CertificationRepository;
import com.example.hrtool.repository.DepartmentRepository;
import com.example.hrtool.repository.LocationRepository;
import com.example.hrtool.repository.PositionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashSet;

@Component
@RequiredArgsConstructor
public class EmployeePatchHelper {

    private final DepartmentRepository departmentRepository;
    private final LocationRepository locationRepository;
    private final PositionRepository positionRepository;
    private final CertificationRepository certificationRepository;

    public void patchEntity(EmployeeProfile entity, EmployeeProfileDto dto) {
        if (dto.getFirstName() != null) entity.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) entity.setLastName(dto.getLastName());
        if (dto.getGender() != null) entity.setGender(Gender.valueOf(dto.getGender()));
        if (dto.getBirthDate() != null) entity.setBirthDate(LocalDate.parse(dto.getBirthDate()));
        if (dto.getResidence() != null) entity.setResidence(dto.getResidence());
        if (dto.getPhonePrivate() != null) entity.setPhonePrivate(dto.getPhonePrivate());
        if (dto.getDegree() != null) entity.setDegree(Degree.valueOf(dto.getDegree()));
        if (dto.getStatus() != null) entity.setStatus(Status.valueOf(dto.getStatus()));
        if (dto.getSubStatus() != null) entity.setSubStatus(SubStatus.valueOf(dto.getSubStatus()));

        if (dto.getPostalCode() != null) entity.setPostalCode(dto.getPostalCode());
        if (dto.getStreet() != null) entity.setStreet(dto.getStreet());
        if (dto.getHouseNumber() != null) entity.setHouseNumber(dto.getHouseNumber());
        if (dto.getStartDate() != null) entity.setStartDate(dto.getStartDate());

        if (dto.getDepartmentId() != null)
            entity.setDepartment(departmentRepository.findById(dto.getDepartmentId()).orElse(null));

        if (dto.getLocationId() != null)
            entity.setLocation(locationRepository.findById(dto.getLocationId()).orElse(null));

        if (dto.getPositionId() != null)
            entity.setPosition(positionRepository.findById(dto.getPositionId()).orElse(null));

        if (dto.getCertificationIds() != null)
            entity.setCertifications(new HashSet<>(certificationRepository.findAllById(dto.getCertificationIds())));
    }
}


