package com.example.hrtool.service.impl;

import com.example.hrtool.model.EmployeeBlockProgress;
import com.example.hrtool.repository.EmployeeBlockProgressRepository;
import com.example.hrtool.service.BlockProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BlockProgressServiceImpl implements BlockProgressService {
//
//    private final EmployeeBlockProgressRepository repo;
//
//    @Override
//    public void markStarted(Long employeeId, String block) {
//        EmployeeBlockProgress progress = repo.findById(employeeId).orElse(new EmployeeBlockProgress());
//        progress.setEmployeeId(employeeId);
//
//        switch (block.toLowerCase()) {
//            case "personal" -> progress.setPersonalStatus(EmployeeBlockProgress.BlockStatus.STARTED);
//            case "company" -> progress.setCompanyStatus(EmployeeBlockProgress.BlockStatus.STARTED);
//            case "qualification" -> progress.setQualificationStatus(EmployeeBlockProgress.BlockStatus.STARTED);
//            case "finance" -> progress.setFinanceStatus(EmployeeBlockProgress.BlockStatus.STARTED);
//            case "inventory" -> progress.setInventoryStatus(EmployeeBlockProgress.BlockStatus.STARTED);
//            case "access" -> progress.setAccessStatus(EmployeeBlockProgress.BlockStatus.STARTED);
//            case "sap" -> progress.setSapStatus(EmployeeBlockProgress.BlockStatus.STARTED);
//        }
//
//        repo.save(progress);
//    }
//
//    @Override
//    public void markCompleted(Long employeeId, String block) {
//        EmployeeBlockProgress progress = repo.findById(employeeId).orElse(new EmployeeBlockProgress());
//        progress.setEmployeeId(employeeId);
//
//        switch (block.toLowerCase()) {
//            case "personal" -> progress.setPersonalStatus(EmployeeBlockProgress.BlockStatus.COMPLETED);
//            case "company" -> progress.setCompanyStatus(EmployeeBlockProgress.BlockStatus.COMPLETED);
//            case "qualification" -> progress.setQualificationStatus(EmployeeBlockProgress.BlockStatus.COMPLETED);
//            case "finance" -> progress.setFinanceStatus(EmployeeBlockProgress.BlockStatus.COMPLETED);
//            case "inventory" -> progress.setInventoryStatus(EmployeeBlockProgress.BlockStatus.COMPLETED);
//            case "access" -> progress.setAccessStatus(EmployeeBlockProgress.BlockStatus.COMPLETED);
//            case "sap" -> progress.setSapStatus(EmployeeBlockProgress.BlockStatus.COMPLETED);
//        }
//
//        repo.save(progress);
//    }
//
//    @Override
//    public Optional<EmployeeBlockProgress> getByEmployeeId(Long employeeId) {
//        return repo.findById(employeeId);
//    }
}

