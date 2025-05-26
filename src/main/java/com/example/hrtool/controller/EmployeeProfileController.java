package com.example.hrtool.controller;

import com.example.hrtool.dto.EmployeeProfileDto;
import com.example.hrtool.payload.BaseResponse;
import com.example.hrtool.service.EmployeeProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeProfileController {

    private final EmployeeProfileService service;

    @GetMapping
    public BaseResponse<List<EmployeeProfileDto>> getAll() {
        return new BaseResponse<>(true, "OK", service.getAll());
    }

    @GetMapping("/{id}")
    public BaseResponse<EmployeeProfileDto> get(@PathVariable Long id) {
        return new BaseResponse<>(true, "OK", service.getById(id));
    }
//    @GetMapping("personal/{id}")
//    public BaseResponse<EmployeeProfileDto> getPersonalData(@PathVariable Long id) {
//        return new BaseResponse<>(true, "OK", service.getPersonalDataById(id));
//    }

    @PostMapping
    public BaseResponse<EmployeeProfileDto> create(@RequestBody EmployeeProfileDto dto) {
        return new BaseResponse<>(true, "Created", service.create(dto));
    }

    @PutMapping("/{id}")
    public BaseResponse<EmployeeProfileDto> update(@PathVariable Long id, @RequestBody EmployeeProfileDto dto) {
        return new BaseResponse<>(true, "Updated", service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public BaseResponse<String> delete(@PathVariable Long id) {
        service.delete(id);
        return new BaseResponse<>(true, "Deleted", null);
    }

    @GetMapping("/filter")
    public BaseResponse<List<EmployeeProfileDto>> filter(@RequestParam(required = false) String status,
                                                         @RequestParam(required = false) String role,
                                                         @RequestParam(required = false) String name) {
        return new BaseResponse<>(true, "OK", service.filter(status, role, name));
    }

}
