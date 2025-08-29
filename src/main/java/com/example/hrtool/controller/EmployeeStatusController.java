package com.example.hrtool.controller;

import com.example.hrtool.dto.EmployeeBlockStatusDto;
import com.example.hrtool.service.EmployeeStatusService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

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

    @Operation(summary = "Get statuses from related to me", description = "Returns all statuses of employees.")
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

    @Operation(summary = "Get all statuses", description = "Returns all statuses of employees.")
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

//    @PostMapping("/employees/{id}/advance")
//    public ResponseEntity<?> advanceToNextStep(@PathVariable Long id) {
//        boolean success = service.advanceIfValid(id);
//        if (success) {
//            return ResponseEntity.ok().build();
//        } else {
//            return ResponseEntity.badRequest().body("Nicht alle erforderlichen Felder sind ausgefüllt.");
//        }
//    }


//    @PostMapping("/{id}/advance")
//    public ResponseEntity<?> advanceToNext(@PathVariable Long id, Authentication auth) {
//        String currentRole = auth.getAuthorities().stream()
//                .map(GrantedAuthority::getAuthority)
//                .map(r -> r.replace("ROLE_", ""))
//                .findFirst().orElse(null);
//
//        try {
//            service.advanceToNextStep(id, currentRole);
//            return ResponseEntity.ok().build();
//        } catch (IllegalStateException e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }

    @PostMapping("/{id}/advance")
    public ResponseEntity<?> advanceManual(@PathVariable Long id, Authentication auth) {
        String role = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(r -> r.replace("ROLE_", ""))
                .findFirst().orElse(null);
        try {
            service.handleManualAdvance(id, role);
            return ResponseEntity.ok().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }





}

