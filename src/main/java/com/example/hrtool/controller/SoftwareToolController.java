package com.example.hrtool.controller;

import com.example.hrtool.dto.*;
import com.example.hrtool.payload.BaseResponse;
import com.example.hrtool.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tools")
@RequiredArgsConstructor
public class SoftwareToolController {
    private final SoftwareToolService service;

    @GetMapping
    public BaseResponse<List<SoftwareToolDto>> getAll() {
        return new BaseResponse<>(true, "OK", service.getAll());
    }
    @PostMapping
    public BaseResponse<SoftwareToolDto> create(@RequestBody SoftwareToolDto dto) {
        return new BaseResponse<>(true, "Created", service.create(dto));
    }
    @PutMapping("/{id}")
    public BaseResponse<SoftwareToolDto> update(@PathVariable Long id, @RequestBody SoftwareToolDto dto) {
        return new BaseResponse<>(true, "Updated", service.update(id, dto));
    }
    @DeleteMapping("/{id}")
    public BaseResponse<String> delete(@PathVariable Long id) {
        service.delete(id);
        return new BaseResponse<>(true, "Deleted", null);
    }
}
