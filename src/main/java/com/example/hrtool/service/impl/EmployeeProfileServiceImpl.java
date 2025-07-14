package com.example.hrtool.service.impl;


import com.example.hrtool.dto.EmployeeProfileDto;
import com.example.hrtool.dto.SimpleEmployeeDto;
import com.example.hrtool.helper.EmployeePatchHelper;
import com.example.hrtool.model.*;
import com.example.hrtool.model.enums.Degree;
import com.example.hrtool.model.enums.Gender;
import com.example.hrtool.model.enums.Status;
import com.example.hrtool.model.enums.SubStatus;
import com.example.hrtool.repository.*;
import com.example.hrtool.service.EmployeeProfileService;
import io.jsonwebtoken.Jwt;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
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
    private final SystemUserRepository userRepo;

    @Override
    public Long createEmptyProfile() {
        EmployeeProfile profile = new EmployeeProfile();
        profile.setCreatedBy(userRepo.findById(getCurrentUserId())
                .orElseThrow(() -> new RuntimeException("Creator not found")));

        return repository.save(profile).getId();
    }


    @Override
    public Long createWithNameAndSurname(String firstName, String lastName) {
        EmployeeProfile profile = new EmployeeProfile();
        profile.setFirstName(firstName);
        profile.setLastName(lastName);
        profile.setCreatedBy(userRepo.findById(getCurrentUserId())
                .orElseThrow(() -> new RuntimeException("Creator not found")));
        return repository.save(profile).getId();
    }



    // Метод: пользователь начинает обрабатывать сотрудника
    @Override
    public void startProcessing(Long employeeId) {

        Long userId = getCurrentUserId();
        EmployeeProfile employee = repository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        SystemUser user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.getProcessedEmployees().add(employee);
        userRepo.save(user);
    }

    // Метод: пользователь останавливает (abbrechen) обработку
    @Override
    public void abortProcessing(Long employeeId) {

        Long userId = getCurrentUserId();
        EmployeeProfile employee = repository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        SystemUser user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        employee.setAbortedBy(user);
        employee.setProcessingAborted(true);
        repository.save(employee);

        if (!user.getProcessedEmployees().contains(employee)) {
            user.getProcessedEmployees().add(employee);
            userRepo.save(user);
        }
    }

    private Long getCurrentUserId() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("Principal: " + auth.getPrincipal());
        System.out.println("Name: " + auth.getName());
        System.out.println("Authorities: " + auth.getAuthorities());

        SystemUser user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
        return user.getId();
    }


    // Получить всех сотрудников, обработанных данным пользователем
    @Override
    public List<SimpleEmployeeDto> getProcessedEmployeesOfCurrentUser( ) {
        Long userId = getCurrentUserId();
        SystemUser user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return user.getProcessedEmployees().stream()
                .map(this::toSimpleDto)
                .collect(Collectors.toList());
    }


    // Получить всех сотрудников, которых пользователь прервал
    @Override
    public List<SimpleEmployeeDto> getAbortedByCurrentUser( ) {
        Long userId = getCurrentUserId();
        SystemUser user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return repository.findByAbortedBy(user).stream()
                .map(this::toSimpleDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<SimpleEmployeeDto> getAllAbortedProfiles() {
        return repository.findByProcessingAbortedTrue().stream()
                .map(this::toSimpleDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<SimpleEmployeeDto> getAllProcessedProfiles() {
        List<SystemUser> allUsers = userRepo.findAll();

        // Собираем всех сотрудников из processedEmployees всех пользователей
        return allUsers.stream()
                .flatMap(user -> user.getProcessedEmployees().stream())
                .distinct() // исключаем дубликаты
                .map(this::toSimpleDto)
                .collect(Collectors.toList());
    }

    private SimpleEmployeeDto toSimpleDto(EmployeeProfile emp) {
        SimpleEmployeeDto dto = new SimpleEmployeeDto();
        dto.setId(emp.getId());
        dto.setFirstName(emp.getFirstName());
        dto.setLastName(emp.getLastName());
        dto.setEmail(emp.getEmail());
        dto.setDepartmentName(
                emp.getDepartment() != null ? emp.getDepartment().getName() : null
        );
        return dto;
    }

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



    private EmployeeProfileDto toDto(EmployeeProfile entity) {
        EmployeeProfileDto dto = new EmployeeProfileDto();
        dto.setId(entity.getId());
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());

        dto.setGender(entity.getGender() != null ? entity.getGender().name() : null);
        dto.setBirthDate(entity.getBirthDate() != null ? entity.getBirthDate().toString() : null);
        dto.setLinkedinUrl(entity.getLinkedinUrl());
        dto.setEmail(entity.getEmail());
        dto.setResidence(entity.getResidence());
        dto.setPostalCode(entity.getPostalCode());
        dto.setStreet(entity.getStreet());
        dto.setHouseNumber(entity.getHouseNumber());
        dto.setTitleIfTeamLeader(entity.getTitleIfTeamLead());
        dto.setStartDate(entity.getStartDate());
        dto.setPhonePrivate(entity.getPhonePrivate());

        dto.setDegree(entity.getDegree() != null ? entity.getDegree().name() : null);
        dto.setStatus(entity.getStatus() != null ? entity.getStatus().name() : null);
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
