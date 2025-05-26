package com.example.hrtool.controller;

import com.example.hrtool.dto.EmployeeBlockStatusDto;
import com.example.hrtool.service.EmployeeStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class EmployeeStatusController {

    private final EmployeeStatusService service;


//    @GetMapping
//    public ResponseEntity<List<EmployeeBlockStatusDto>> getEmployeeStatusesByRole(
//            @RequestParam(required = false) String role
//    ) {
//        List<EmployeeBlockStatusDto> result;
//        if (role != null && !role.isBlank()) {
//            result = service.getStatusByRole(role);
//        } else {
//            result = service.getAllStatus();
//        }
//
//        return ResponseEntity.ok(result);
//    }


    @GetMapping
    public ResponseEntity<List<EmployeeBlockStatusDto>> getEmployeeStatusesByRole(Authentication authentication) {
        String role = authentication.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .map(r -> r.replace("ROLE_", "")) // Превращает "ROLE_HR" → "HR"
                .orElse(null);

        List<EmployeeBlockStatusDto> result = service.getStatusByRole(role);
        return ResponseEntity.ok(result);
    }


    @GetMapping("/filter")
    public List<EmployeeBlockStatusDto> filterByBlockStatus(
            @RequestParam(required = false) Boolean personalData,
            @RequestParam(required = false) Boolean companyData,
            @RequestParam(required = false) Boolean qualificationData,
            @RequestParam(required = false) Boolean financeData,
            @RequestParam(required = false) Boolean inventoryData,
            @RequestParam(required = false) Boolean accessData,
            @RequestParam(required = false) Boolean sapNumber
    ) {
        return service.getFilteredStatus(personalData, companyData, qualificationData, financeData, inventoryData, accessData, sapNumber);
    }


    @GetMapping("/search")
    public List<EmployeeBlockStatusDto> searchByName(@RequestParam String name) {
        return service.getAllStatus().stream()
                .filter(dto -> dto.getFullName().toLowerCase().contains(name.toLowerCase()))
                .toList();
    }

    @GetMapping("/advanced")
    public List<EmployeeBlockStatusDto> getAdvancedFilteredStatus(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean personalData,
            @RequestParam(required = false) Boolean companyData,
            @RequestParam(required = false) Boolean qualificationData,
            @RequestParam(required = false) Boolean financeData,
            @RequestParam(required = false) Boolean inventoryData,
            @RequestParam(required = false) Boolean accessData,
            @RequestParam(required = false) Boolean sapNumber
    ) {
        return service.getAdvancedFilteredStatus(role, name, personalData, companyData, qualificationData,
                financeData, inventoryData, accessData, sapNumber);
    }
}

