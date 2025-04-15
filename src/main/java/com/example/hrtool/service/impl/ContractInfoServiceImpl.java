package com.example.hrtool.service.impl;


import com.example.hrtool.dto.*;
import com.example.hrtool.model.*;
import com.example.hrtool.repository.*;
import com.example.hrtool.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContractInfoServiceImpl implements ContractInfoService {
    private final ContractInfoRepository repository;
    private final EmployeeProfileRepository employeeRepository;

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

    private ContractInfoDto toDto(ContractInfo e) {
        ContractInfoDto dto = new ContractInfoDto();
        dto.setId(e.getId());
        dto.setEmployeeId(e.getEmployee().getId());
        dto.setContractType(e.getContractType());
        dto.setPaymentType(e.getPaymentType());
        dto.setProbation(e.getProbation());
        dto.setSalaryMatrix(e.getSalaryMatrix());
        dto.setWorkingHoursPerWeek(e.getWorkingHoursPerWeek());
        dto.setWorkingDaysPerWeek(e.getWorkingDaysPerWeek());
        return dto;
    }
    private ContractInfo toEntity(ContractInfoDto dto) {
        ContractInfo c = new ContractInfo();
        c.setEmployee(employeeRepository.findById(dto.getEmployeeId()).orElse(null));
        c.setContractType(dto.getContractType());
        c.setPaymentType(dto.getPaymentType());
        c.setProbation(dto.getProbation());
        c.setSalaryMatrix(dto.getSalaryMatrix());
        c.setWorkingHoursPerWeek(dto.getWorkingHoursPerWeek());
        c.setWorkingDaysPerWeek(dto.getWorkingDaysPerWeek());
        return c;
    }
}
