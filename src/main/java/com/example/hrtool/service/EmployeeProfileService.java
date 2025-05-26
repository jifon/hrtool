package com.example.hrtool.service;

import com.example.hrtool.dto.EmployeeProfileDto;
import java.util.List;

public interface EmployeeProfileService {
    List<EmployeeProfileDto> getAll();
    EmployeeProfileDto getById(Long id);
    EmployeeProfileDto create(EmployeeProfileDto dto);
    EmployeeProfileDto update(Long id, EmployeeProfileDto dto);
    void delete(Long id);
    List<EmployeeProfileDto> filter(String status, String role, String name);

    //   EmployeeProfileDto getPersonalDataById(Long id);
}