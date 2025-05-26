package com.example.hrtool.service.impl;


import com.example.hrtool.dto.AccessDataDto;
import com.example.hrtool.exception.ModelNotFoundException;
import com.example.hrtool.mapper.MappingUtils;
import com.example.hrtool.model.AccessData;
import com.example.hrtool.model.ContractInfo;
import com.example.hrtool.repository.AccessDataRepository;
import com.example.hrtool.service.AccessDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccessDataServiceImpl implements AccessDataService {

    private final AccessDataRepository repository;
    private final MappingUtils mappingUtils;

    @Override
    public List<AccessDataDto> getAll() {
        return repository.findAll()
                .stream()
                .map(mappingUtils::mapToAccessDataDto)
                .collect(Collectors.toList());
    }

    @Override
    public AccessDataDto create(AccessDataDto dto) {
        return mappingUtils.mapToAccessDataDto(repository.save(mappingUtils.mapToAccessData(dto)));
    }

    @Override
    public AccessDataDto update(Long id, AccessDataDto dto) {
        AccessData entity = mappingUtils.mapToAccessData(dto);
        entity.setId(id);
        return mappingUtils.mapToAccessDataDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public AccessDataDto findById(Long id) {
        return mappingUtils.mapToAccessDataDto(repository.findAccessDataById(id).orElseThrow(() -> new ModelNotFoundException("Access data by Id " + id + " was not found")));
    }

}

