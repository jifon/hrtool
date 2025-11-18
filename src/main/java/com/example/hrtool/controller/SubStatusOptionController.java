package com.example.hrtool.controller;

import com.example.hrtool.dto.SubStatusOptionDto;
import com.example.hrtool.model.options.SubStatusOption;
import com.example.hrtool.repository.SubStatusOptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/substatus-options")
@RequiredArgsConstructor
public class SubStatusOptionController {

    private final SubStatusOptionRepository subRepo;
    private List<SubStatusOption> subStatusOptions;

    @GetMapping
    public List<SubStatusOptionDto> getAllSubStatusOptions() {
        List<SubStatusOption> subStatusOptions = subRepo.findAll();

        return subStatusOptions.stream().map(subStatus -> {
            SubStatusOptionDto dto = new SubStatusOptionDto();
            dto.setId(subStatus.getId());
            dto.setValue(subStatus.getValue());
            return dto;
        }).toList();
    }

    @PostMapping
    public SubStatusOption create(@RequestBody SubStatusOption option) {
        return subRepo.save(option);
    }


    @PutMapping("/{id}")
    public SubStatusOption update(@PathVariable Long id, @RequestBody SubStatusOption updated) {
        SubStatusOption existing = subRepo.findById(id).orElseThrow();
        existing.setValue(updated.getValue());
        if (updated.getParentStatus() != null) {
            existing.setParentStatus(updated.getParentStatus());
        }
        return subRepo.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        subRepo.deleteById(id);
    }
}
