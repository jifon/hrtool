package com.example.hrtool.service.impl;


import com.example.hrtool.dto.ContractInfoDto;
import com.example.hrtool.model.ContractInfo;
import com.example.hrtool.repository.*;
import com.example.hrtool.service.ContractInfoService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContractInfoServiceImpl implements ContractInfoService {
    private final ContractInfoRepository repository;
    private final EmployeeProfileRepository employeeRepository;
    private final VertragstypOptionRepository vertragstypOptionRepository;
    private final VertragsartOptionRepository vertragsartOptionRepository;
    private final ProbezeitOptionRepository probezeitOptionRepository;
    private final WorkDaysOptionRepository workDaysOptionRepository;


    public List<ContractInfoDto> getAll() {
        return repository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }


    public ContractInfoDto getById(Long id) {
        return repository.findById(id).map(this::toDto).orElse(null);
    }


    public ContractInfoDto create(ContractInfoDto dto) {
        return toDto(repository.save(toEntity(dto)));
    }


    public ContractInfoDto update(Long id, ContractInfoDto dto) {
        ContractInfo entity = toEntity(dto);
        entity.setId(id);
        return toDto(repository.save(entity));
    }


    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public ContractInfoDto getByEmployeeId(Long employeeId) {
        return repository.findByEmployeeId(employeeId).map(this::toDto).orElse(null);
    }


    @Override
    public ContractInfoDto updateByEmployeeId(Long employeeId, ContractInfoDto dto) {

        ContractInfo existing = repository.findByEmployeeId(employeeId).orElse(null);

        if (existing == null) {
            ContractInfo newContract = toEntity(dto);
            newContract.setEmployee(employeeRepository.findById(employeeId)
                    .orElseThrow(() -> new EntityNotFoundException("Employee not found")));
            return toDto(repository.save(newContract));
        }

        // Vertragstyp (null = очистить)
        if (dto.getContractTypeId() == null) {
            existing.setContractType(null);
        } else {
            existing.setContractType(
                    vertragstypOptionRepository.findById(dto.getContractTypeId())
                            .orElseThrow(() -> new EntityNotFoundException("Vertragstyp not found"))
            );
        }

        //  Vertragsart (null = очистить)
        if (dto.getPaymentTypeId() == null) {
            existing.setPaymentType(null);
        } else {
            existing.setPaymentType(
                    vertragsartOptionRepository.findById(dto.getPaymentTypeId())
                            .orElseThrow(() -> new EntityNotFoundException("Vertragsart not found"))
            );
        }

        //  Probezeit (null = очистить)
        if (dto.getProbationId() == null) {
            existing.setProbation(null);
        } else {
            existing.setProbation(
                    probezeitOptionRepository.findById(dto.getProbationId())
                            .orElseThrow(() -> new EntityNotFoundException("Probezeit not found"))
            );
        }

        //  WorkDays (null = очистить)
        if (dto.getWorkingDaysPerWeekId() == null) {
            existing.setWorkingDaysPerWeek(null);
        } else {
            existing.setWorkingDaysPerWeek(
                    workDaysOptionRepository.findById(dto.getWorkingDaysPerWeekId())
                            .orElseThrow(() -> new EntityNotFoundException("WorkDays not found"))
            );
        }

        existing.setWorkingHoursPerWeek(dto.getWorkingHoursPerWeek());
        existing.setCompanyCar(dto.getCompanyCar());

        existing.setCompensationLevel(dto.getCompensationLevel());

        existing.setFixedSalaryStage1(dto.getFixedSalaryStage1());
        existing.setVariableSalaryStage1(dto.getVariableSalaryStage1());
        existing.setBonusStage1(dto.getBonusStage1());

        existing.setFixedSalaryStage2(dto.getFixedSalaryStage2());
        existing.setVariableSalaryStage2(dto.getVariableSalaryStage2());
        existing.setBonusStage2(dto.getBonusStage2());

        existing.setContractSent(dto.isContractSent());
        existing.setContractSigned(dto.isContractSigned());

        existing.setStage2StartDate(dto.getStage2StartDate());

        return toDto(repository.save(existing));
    }

    @Override
    public ContractInfoDto updateContractStatus(Long employeeId, boolean sent, boolean signed) {
        ContractInfo existing = repository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("ContractInfo not found"));

        if (sent) existing.setContractSent(true);
        if (signed) {
            if (!existing.isContractSent()) {
                throw new IllegalStateException("Contract must be sent before signing.");
            }
            existing.setContractSigned(true);
        }

        return toDto(repository.save(existing));
    }


    private ContractInfoDto toDto(ContractInfo e) {
        ContractInfoDto dto = new ContractInfoDto();
        dto.setId(e.getId());
        dto.setEmployeeId(e.getEmployee().getId());
        dto.setContractTypeId(
                e.getContractType() != null ? e.getContractType().getId() : null
        );
//        dto.setPaymentType(e.getPaymentType());
        dto.setPaymentTypeId(
                e.getPaymentType() != null ? e.getPaymentType().getId() : null
        );
//        dto.setProbation(e.getProbation());
        dto.setProbationId(
                e.getProbation() != null ? e.getProbation().getId() : null
        );

        dto.setWorkingHoursPerWeek(e.getWorkingHoursPerWeek());
//        dto.setWorkingDaysPerWeek(e.getWorkingDaysPerWeek());

        dto.setWorkingDaysPerWeekId(
                e.getWorkingDaysPerWeek() != null ? e.getWorkingDaysPerWeek().getId() : null
        );
        dto.setCompanyCar(e.getCompanyCar());

        dto.setCompensationLevel(e.getCompensationLevel());
        dto.setFixedSalaryStage1(e.getFixedSalaryStage1());
        dto.setVariableSalaryStage1(e.getVariableSalaryStage1());
        dto.setBonusStage1(e.getBonusStage1());
        dto.setFixedSalaryStage2(e.getFixedSalaryStage2());
        dto.setVariableSalaryStage2(e.getVariableSalaryStage2());
        dto.setBonusStage2(e.getBonusStage2());
        dto.setContractSent(e.isContractSent());
        dto.setContractSigned(e.isContractSigned());
        dto.setStage2StartDate(e.getStage2StartDate());

        return dto;
    }


    private ContractInfo toEntity(ContractInfoDto dto) {
        ContractInfo c = new ContractInfo();
        c.setEmployee(employeeRepository.findById(dto.getEmployeeId()).orElse(null));
        if (dto.getContractTypeId() != null) {
            c.setContractType(
                    vertragstypOptionRepository.findById(dto.getContractTypeId())
                            .orElseThrow(() -> new EntityNotFoundException("Vertragstyp not found"))
            );
        }

//        c.setPaymentType(dto.getPaymentType());
        if (dto.getPaymentTypeId() != null) {
            c.setPaymentType(
                    vertragsartOptionRepository.findById(dto.getPaymentTypeId())
                            .orElseThrow(() -> new EntityNotFoundException("Vertragsart not found"))
            );
        }

//        c.setProbation(dto.getProbation());
        if (dto.getProbationId() != null) {
            c.setProbation(
                    probezeitOptionRepository.findById(dto.getProbationId())
                            .orElseThrow(() -> new EntityNotFoundException("Probezeit not found"))
            );
        }
        c.setWorkingHoursPerWeek(dto.getWorkingHoursPerWeek());
//        c.setWorkingDaysPerWeek(dto.getWorkingDaysPerWeek());
        if (dto.getWorkingDaysPerWeekId() != null) {
            c.setWorkingDaysPerWeek(
                    workDaysOptionRepository.findById(dto.getWorkingDaysPerWeekId())
                            .orElseThrow(() -> new EntityNotFoundException("WorkDays not found"))
            );
        }
        c.setCompanyCar(dto.getCompanyCar());

        c.setCompensationLevel(dto.getCompensationLevel());
        c.setFixedSalaryStage1(dto.getFixedSalaryStage1());
        c.setVariableSalaryStage1(dto.getVariableSalaryStage1());
        c.setBonusStage1(dto.getBonusStage1());
        c.setFixedSalaryStage2(dto.getFixedSalaryStage2());
        c.setVariableSalaryStage2(dto.getVariableSalaryStage2());
        c.setBonusStage2(dto.getBonusStage2());
        c.setContractSent(dto.isContractSent());
        c.setContractSigned(dto.isContractSigned());
        c.setStage2StartDate(dto.getStage2StartDate());

        return c;
    }
}
