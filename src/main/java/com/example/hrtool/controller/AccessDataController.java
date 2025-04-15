package com.example.hrtool.controller;


import com.example.hrtool.dto.*;
import com.example.hrtool.payload.BaseResponse;
import com.example.hrtool.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/access")
@RequiredArgsConstructor
public class AccessDataController {
    private final AccessDataService service;

    @GetMapping
    public BaseResponse<List<AccessDataDto>> getAll() {
        return new BaseResponse<>(true, "OK", service.getAll());
    }
    @GetMapping("/{id}")
    public BaseResponse<AccessDataDto> get(@PathVariable Long id) {
        return new BaseResponse<>(true, "OK", service.getById(id));
    }
    @PostMapping
    public BaseResponse<AccessDataDto> create(@RequestBody AccessDataDto dto) {
        return new BaseResponse<>(true, "Created", service.create(dto));
    }
    @PutMapping("/{id}")
    public BaseResponse<AccessDataDto> update(@PathVariable Long id, @RequestBody AccessDataDto dto) {
        return new BaseResponse<>(true, "Updated", service.update(id, dto));
    }
    @DeleteMapping("/{id}")
    public BaseResponse<String> delete(@PathVariable Long id) {
        service.delete(id);
        return new BaseResponse<>(true, "Deleted", null);
    }
}
