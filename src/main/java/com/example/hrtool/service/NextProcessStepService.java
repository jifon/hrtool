package com.example.hrtool.service;

import com.example.hrtool.dto.EmployeeBlockStatusDto;
import com.example.hrtool.model.EmployeeProfile;
import com.example.hrtool.model.SystemUser;
import com.example.hrtool.repository.EmployeeProfileRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class NextProcessStepService implements NextProcessStepUseCase {

    private final EmployeeProfileRepository repository;
    private final BlockValidationService validationService;
    private final EmployeeStatusService employeeStatusService;

    public NextProcessStepService(
            EmployeeProfileRepository repository,
            BlockValidationService validationService, EmployeeStatusService employeeStatusService
    ) {
        this.repository = repository;
        this.validationService = validationService;
        this.employeeStatusService = employeeStatusService;
    }

    @Override
    public void proceed(Long employeeId, SystemUser.Role role) {

        EmployeeProfile employee = repository.findById(employeeId)
                .orElseThrow();

        // Валидируем ТОЛЬКО текущую роль
        validationService.validate(employee, role);

        // Фиксируем completion
        markCompleted(employee, role);


        EmployeeBlockStatusDto dto = employeeStatusService
                .getAllStatus()
                .stream()
                .filter(d -> d.getId().equals(employeeId))
                .findFirst()
                .orElseThrow();

        // Пересчитываем state machine
        employee.setActiveProcessSteps(
                ProcessStateResolver.resolve(employee, dto)
        );

        repository.save(employee);
    }

    private void markCompleted(EmployeeProfile e, SystemUser.Role role) {
        switch (role) {
            case RECRUITING -> e.setRecruitingCompleted(true);
            case BEREICHSLEITER -> e.setBereichsleiterCompleted(true);
            case HR -> e.setHrCompleted(true);
            case KL -> e.setKlCompleted(true);
            case IT -> e.setItCompleted(true);
        }
    }
}

