package com.example.hrtool.controller;

import com.example.hrtool.model.options.GenderOption;
import com.example.hrtool.repository.GenderOptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gender-options")
//@RequiredArgsConstructor
public class GenderOptionController {

    private final GenderOptionRepository repository;

    public GenderOptionController(GenderOptionRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public GenderOption create(@RequestBody GenderOption option) {
        return repository.save(option);
    }

    @GetMapping
    public List<GenderOption> getAll() {
        return repository.findAll();
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repository.deleteById(id);
    }

    @PutMapping("/{id}")
    public GenderOption update(@PathVariable Long id, @RequestBody GenderOption updated) {
        return repository.findById(id).map(option -> {
            option.setValue(updated.getValue());
            return repository.save(option);
        }).orElseThrow(() -> new RuntimeException("Gender not found"));
    }
}
