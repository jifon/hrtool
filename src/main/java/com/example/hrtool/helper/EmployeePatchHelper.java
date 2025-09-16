package com.example.hrtool.helper;


import com.example.hrtool.dto.EmployeeProfileDto;
import com.example.hrtool.model.EmployeeProfile;
import com.example.hrtool.model.enums.Status;
import com.example.hrtool.model.enums.SubStatus;
import com.example.hrtool.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashSet;

@Component
@RequiredArgsConstructor
public class EmployeePatchHelper {

    private final DepartmentRepository departmentRepository;
    private final GenderOptionRepository genderOptionRepository;
    private final DegreeOptionRepository degreeOptionRepository;
    private final LocationRepository locationRepository;
    private final PositionRepository positionRepository;
    private final CertificationRepository certificationRepository;

    public void patchEntity(EmployeeProfile entity, EmployeeProfileDto dto) {
        if (dto.getFirstName() != null) entity.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) entity.setLastName(dto.getLastName());
//        if (dto.getGender() != null) {
//            String genderInput = dto.getGender().toUpperCase().replace("Ä", "AE");
//            try {
//                entity.setGender(Gender.valueOf(genderInput));
//            } catch (IllegalArgumentException e) {
//                throw new RuntimeException("Ungültiger Wert für Geschlecht: " + dto.getGender());
//            }
//        }
        if (dto.getGenderId() != null && dto.getGenderId() > 0)
            entity.setGender(genderOptionRepository.findById(dto.getGenderId()).orElse(null));
        if (dto.getEmail() != null) entity.setEmail(dto.getEmail());
        if (dto.getBirthDate() != null && !dto.getBirthDate().isBlank()) {
            try {
                entity.setBirthDate(LocalDate.parse(dto.getBirthDate()));
            } catch (DateTimeParseException e) {
                throw new RuntimeException("Ungültiges Geburtsdatum: " + dto.getBirthDate());
            }
        }
//        if (dto.getBirthDate() != null) entity.setBirthDate(LocalDate.parse(dto.getBirthDate()));
        if (dto.getResidence() != null) entity.setResidence(dto.getResidence());
        if (dto.getPhonePrivate() != null) entity.setPhonePrivate(dto.getPhonePrivate());
//        if (dto.getDegree() != null && !dto.getDegree().isBlank()) {
//            String degreeInput = dto.getDegree().trim();
//            if (!degreeInput.equals("-")) {
//                try {
//                    entity.setDegree(Degree.valueOf(degreeInput));
//                } catch (IllegalArgumentException e) {
//                    throw new RuntimeException("Ungültiger Wert für Abschluss: " + degreeInput);
//                }
//            }
//        }
        if (dto.getDegreeId() != null && dto.getDegreeId() > 0)
            entity.setDegree(degreeOptionRepository.findById(dto.getDegreeId()).orElse(null));

        if (dto.getStatus() != null) entity.setStatus(Status.valueOf(dto.getStatus()));
        if (dto.getSubStatus() != null && !dto.getSubStatus().isBlank()) {
            String subStatusInput = dto.getSubStatus().trim();
            if (!subStatusInput.equals("-")) {
                try {
                    entity.setSubStatus(SubStatus.valueOf(subStatusInput));
                } catch (IllegalArgumentException e) {
                    throw new RuntimeException("Ungültiger Wert für Substatus: " + subStatusInput);
                }
            }
        }

//        if (dto.getSubStatus() != null) entity.setSubStatus(SubStatus.valueOf(dto.getSubStatus()));

        if (dto.getPostalCode() != null) entity.setPostalCode(dto.getPostalCode());
        if (dto.getStreet() != null) entity.setStreet(dto.getStreet());
        if (dto.getHouseNumber() != null) entity.setHouseNumber(dto.getHouseNumber());
        if (dto.getTitleIfTeamLeader() != null) entity.setTitleIfTeamLead(dto.getTitleIfTeamLeader());
        if (dto.getStartDate() != null) entity.setStartDate(dto.getStartDate());

        if (dto.getDepartmentId() != null && dto.getDepartmentId() > 0)
            entity.setDepartment(departmentRepository.findById(dto.getDepartmentId()).orElse(null));

        if (dto.getLocationId() != null && dto.getLocationId() > 0)
            entity.setLocation(locationRepository.findById(dto.getLocationId()).orElse(null));


        if (dto.getPositionId() != null)
            entity.setPosition(positionRepository.findById(dto.getPositionId()).orElse(null));

        if (dto.getCertificationIds() != null)
            entity.setCertifications(new HashSet<>(certificationRepository.findAllById(dto.getCertificationIds())));
    }
}


