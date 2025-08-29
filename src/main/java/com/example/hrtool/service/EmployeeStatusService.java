package com.example.hrtool.service;

import com.example.hrtool.dto.BlockCompletionStatusDto;
import com.example.hrtool.dto.EmployeeBlockStatusDto;
import com.example.hrtool.dto.EmployeeProfileDto;
import com.example.hrtool.model.AccessData;
import com.example.hrtool.model.ContractInfo;
import com.example.hrtool.model.EmployeeProfile;
import com.example.hrtool.model.Inventory;

import java.util.List;

public interface EmployeeStatusService {

    List<EmployeeBlockStatusDto> getAllStatus();


//    EmployeeProfileDto mapToDto(EmployeeProfile profile,
//                                ContractInfo contractInfo,
//                                Inventory inventory,
//                                AccessData accessData);
//
//    String resolveStatus(EmployeeProfile profile);
//
//    boolean dtoField(Object value);




//    List<EmployeeBlockStatusDto> getFilteredStatus(
//            Boolean filled,
//            String status,
//            String search
//    );

    List<EmployeeBlockStatusDto> getFilteredStatus(Boolean personalData, Boolean companyData, Boolean qualificationData,
                                                   Boolean financeData, Boolean inventoryData, Boolean accessData, Boolean sapNumber);

    List<EmployeeBlockStatusDto> getStatusByRole(String role);

    List<EmployeeBlockStatusDto> getAdvancedFilteredStatus(String role, String name, Boolean personalData, Boolean companyData, Boolean qualificationData, Boolean financeData, Boolean inventoryData, Boolean accessData, Boolean sapNumber);


    void handleManualAdvance(Long id, String role);

    BlockCompletionStatusDto getCompletionStatusByEmployeeId(Long id);

//    List<EmployeeBlockStatusDto> getFilteredStatus(
//            Boolean filled,
//            String status,
//            String search
//    );
}