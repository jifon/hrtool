package com.example.hrtool.service.impl;

import com.example.hrtool.dto.BlockCompletionStatusDto;
import com.example.hrtool.model.*;
import com.example.hrtool.repository.*;
import com.example.hrtool.service.EmployeeStatusService;

import com.example.hrtool.model.enums.AbortState;
import com.example.hrtool.dto.EmployeeBlockStatusDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static com.example.hrtool.model.EmployeeBlockProgress.BlockStatus.COMPLETED;

@Service
@RequiredArgsConstructor
public class EmployeeStatusServiceImpl implements EmployeeStatusService {

    private final EmployeeProfileRepository profileRepository;
    private final ContractInfoRepository contractInfoRepository;
    private final InventoryRepository inventoryRepository;
    private final AccessDataRepository accessDataRepository;
    private final EmployeeBlockProgressRepository blockProgressRepository;

    @Override
    public List<EmployeeBlockStatusDto> getAllStatus() {
        return profileRepository.findAllByProcessingAbortedFalse().stream()
                .map(this::buildStatusDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<EmployeeBlockStatusDto> getAdvancedFilteredStatus(String role, String name,
                                                                  Boolean personalData, Boolean companyData,
                                                                  Boolean qualificationData, Boolean financeData,
                                                                  Boolean inventoryData, Boolean accessData, Boolean sapNumber) {
        return getAllStatus().stream()
                .filter(dto -> role == null || dto.getCurrentStatuses().stream()
                .anyMatch(r -> r.equalsIgnoreCase(role)))
                .filter(dto -> name == null || dto.getFullName().toLowerCase().contains(name.toLowerCase()))
                .filter(dto -> personalData == null || dto.isPersonalDataFilled() == personalData)
                .filter(dto -> companyData == null || dto.isCompanyDataFilled() == companyData)
                .filter(dto -> qualificationData == null || dto.isQualificationDataFilled() == qualificationData)
                .filter(dto -> financeData == null || dto.isFinanceDataFilled() == financeData)
                .filter(dto -> inventoryData == null || dto.isInventoryDataFilled() == inventoryData)
                .filter(dto -> accessData == null || dto.isAccessDataFilled() == accessData)
                .filter(dto -> sapNumber == null || dto.isSapNumberFilled() == sapNumber)
                .toList();
    }


    @Override
    public void handleManualAdvance(Long employeeId, String role) {
        EmployeeProfile profile = profileRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Not found"));

        EmployeeBlockProgress progress = blockProgressRepository.findById(employeeId)
                .orElse(new EmployeeBlockProgress());

        EmployeeBlockStatusDto dto = buildStatusDto(profile);
        List<String> missing = getMissingFieldsForRole(role, dto);

        if (!missing.isEmpty()) {
            throw new IllegalStateException("Fehlende Felder: " + String.join(", ", missing));
        }

        switch (role.toUpperCase()) {
            case "RECRUITING" -> {} // уже доступен Bereichsleiter

            case "BEREICHSLEITER" -> {
                if (dto.isFinanceDataFilled()) progress.setAssignedToKaufl(true);
                if (dto.isFinanceDataFilled() && dto.isQualificationDataFilled()) {
                    progress.setAssignedToHr(true);
                }
            }

            case "KL" -> progress.setKaufStatus(EmployeeBlockProgress.BlockStatus.COMPLETED);
            case "HR" -> progress.setHrStatus(EmployeeBlockProgress.BlockStatus.COMPLETED);
            case "IT" -> {
                progress.setItStatus(EmployeeBlockProgress.BlockStatus.COMPLETED);
                progress.setAccessStatus(EmployeeBlockProgress.BlockStatus.COMPLETED);
            }
        }

        if (progress.isHrStatusCompleted() && progress.isKaufStatusCompleted()) {
            progress.setAssignedToIt(true);
        }

        progress.setEmployeeId(employeeId);
        blockProgressRepository.save(progress);
    }

    private List<String> getMissingFieldsForRole(String role, EmployeeBlockStatusDto dto) {
        List<String> missing = new ArrayList<>();
        switch (role.toUpperCase()) {
            case "RECRUITING":
                if (!dto.isPersonalDataFilled()) missing.add("Persönliche Daten");
                if (!dto.isCompanyDataFilled()) missing.add("Betriebliche Daten");
                break;
            case "BEREICHSLEITER":
                if (!dto.isQualificationDataFilled()) missing.add("Qualifikation");
                if (!dto.isFinanceDataFilled()) missing.add("Kommerzielle Daten");
                if (!dto.isInventoryDataFilled()) missing.add("Inventardaten");
                break;
            case "HR":
//                if (!dto.isAccessDataFilled()) missing.add("Namekürzel / Personalnummer");
                if (!dto.isHrAccessFilled()) missing.add("Namekürzel / Personalnummer");

                break;
            case "KL":
                if (!dto.isSapNumberFilled()) missing.add("SAP Nummer");
                break;
            case "IT":
                if (!dto.isInventoryNrFilled()) missing.add("Inventarnummern");
                if (!dto.isAccessDataFilled()) missing.add("Zugangsdaten");
                break;

        }
        return missing;
    }





    @Override
    public List<EmployeeBlockStatusDto> getStatusByRole(String role) {
        return profileRepository.findAllByProcessingAbortedFalse().stream()
                .map(this::buildStatusDto)
                .filter(dto -> dto.getCurrentStatuses().stream().anyMatch(r -> r.equalsIgnoreCase(role))
                )
                .collect(Collectors.toList());
    }





    @Override
    public List<EmployeeBlockStatusDto> getFilteredStatus(Boolean personalData, Boolean companyData, Boolean qualificationData,
                                                          Boolean financeData, Boolean inventoryData, Boolean accessData, Boolean sapNumber) {
        return getAllStatus().stream()
                .filter(dto -> personalData == null || dto.isPersonalDataFilled() == personalData)
                .filter(dto -> companyData == null || dto.isCompanyDataFilled() == companyData)
                .filter(dto -> qualificationData == null || dto.isQualificationDataFilled() == qualificationData)
                .filter(dto -> financeData == null || dto.isFinanceDataFilled() == financeData)
                .filter(dto -> inventoryData == null || dto.isInventoryDataFilled() == inventoryData)
                .filter(dto -> accessData == null || dto.isAccessDataFilled() == accessData)
                .filter(dto -> sapNumber == null || dto.isSapNumberFilled() == sapNumber)
                .toList();
    }




    private EmployeeBlockStatusDto buildStatusDto(EmployeeProfile profile) {

        ContractInfo contract = contractInfoRepository.findByEmployeeId(profile.getId()).orElse(null);
        Inventory inventory = inventoryRepository.findByEmployee_Id(profile.getId()).orElse(null);
        AccessData access = accessDataRepository.findAccessDataByEmployeeId(profile.getId()).orElse(null);
        EmployeeBlockProgress progress = blockProgressRepository.findById(profile.getId()).orElse(null);

        EmployeeBlockStatusDto dto = new EmployeeBlockStatusDto();
        dto.setId(profile.getId());
        dto.setFullName(profile.getFirstName() + " " + profile.getLastName());

        dto.setPersonalDataFilled(isPersonalDataFilled(profile));
        dto.setCompanyDataFilled(isCompanyDataFilled(profile));
        dto.setQualificationDataFilled(isQualificationDataFilled(profile));
        dto.setFinanceDataFilled(contract != null && isFinanceDataFilled(contract));

        dto.setInventoryDataFilled(isInventorySelected(inventory));
        dto.setInventoryNrFilled(isInventoryNrFilled(inventory));

        dto.setHrCompleted(progress != null && progress.getHrStatus() == COMPLETED);
        dto.setKlCompleted(progress != null && progress.getKaufStatus() == COMPLETED);
        dto.setItCompleted(progress != null && progress.getItStatus() == COMPLETED);

        dto.setHrAccessFilled(access != null && isAccessPartFilledByHr(access));
        dto.setKlAccessFilled(access != null && isAccessPartFilledByKaufl(access));
        dto.setItAccessFilled(access != null && isAccessPartFilledByIt(access));

        // ВАЖНО: sapNumberFilled = часть KL
        dto.setSapNumberFilled(access != null && isAccessPartFilledByKaufl(access));

        // ВАЖНО: accessDataFilled = ВСЕ части (HR+KL+IT)
        dto.setAccessDataFilled(access != null && isAccessDataFilled(access));

        // ---- статусы ролей (Recruiting/Bereichsleiter/HR/KL/IT/Complete) ----
        Set<String> statuses = new HashSet<>(resolveStatuses(dto));

        // ---- A-Status при Abbruch ----
        if (profile.getAbortState() == AbortState.IN_PROGRESS) {
            statuses.add("A");
        }

        dto.setCurrentStatuses(statuses);

        // ---- Abort данные для UI ----
        dto.setAbortState(profile.getAbortState() == null ? AbortState.NONE : profile.getAbortState());

        dto.setAbortRequiredRoles(
                profile.getAbortRequiredRoles() == null ? null :
                        profile.getAbortRequiredRoles().stream().map(Enum::name).collect(Collectors.toSet())
        );

        dto.setAbortConfirmedRoles(
                profile.getAbortConfirmedRoles() == null ? null :
                        profile.getAbortConfirmedRoles().stream().map(Enum::name).collect(Collectors.toSet())
        );

        return dto;
    }


    private List<String> resolveStatuses(EmployeeBlockStatusDto dto) {
        List<String> roles = new ArrayList<>();

        if (!dto.isPersonalDataFilled() || !dto.isCompanyDataFilled()) {
            roles.add("Recruiting");
            return roles; // только Recruiting
        }

        if (!dto.isQualificationDataFilled() || !dto.isFinanceDataFilled() || !dto.isInventoryDataFilled()) {
            roles.add("Bereichsleiter");
        }

        if (dto.isFinanceDataFilled() && dto.isQualificationDataFilled() && !dto.isHrCompleted()) {
            roles.add("HR");
        }

        if (dto.isFinanceDataFilled() && !dto.isKlCompleted()) {
            roles.add("KL");
        }

        if (dto.isInventoryDataFilled() && dto.isPersonalDataFilled() && dto.isKlCompleted() && dto.isHrCompleted() && !dto.isItCompleted()) {
            roles.add("IT");
        }

        if (dto.isInventoryNrFilled() && dto.isAccessDataFilled() && dto.isItCompleted()) {
            roles.add("Complete");
        }

        return roles;
    }


    private boolean isPersonalDataFilled(EmployeeProfile profile) {
        return notBlank(profile.getFirstName()) && notBlank(profile.getLastName()) && profile.getGender() != null &&
                profile.getBirthDate() != null && notBlank(profile.getResidence()) && notBlank(profile.getStreet()) &&
                notBlank(profile.getHouseNumber()) && notBlank(profile.getPostalCode()) && notBlank(profile.getPhonePrivate());
    }

    private boolean isCompanyDataFilled(EmployeeProfile profile) {
        return profile.getStatus() != null && profile.getDepartment() != null && profile.getStartDate() != null && profile.getLocation() != null;
    }

    private boolean isQualificationDataFilled(EmployeeProfile profile) {
        return profile.getPosition() != null && profile.getCertifications() != null && !profile.getCertifications().isEmpty();
    }

    private boolean isFinanceDataFilled(ContractInfo contract) {
        boolean filledAfter = contract.getFixedSalaryAfterProbation() != null &&
                contract.getVariableSalaryAfterProbation() != null &&
                contract.getBonusAfterProbation() != null;

        boolean filledDuring = contract.getFixedSalaryDuringProbation() != null &&
                contract.getVariableSalaryDuringProbation() != null &&
                contract.getBonusDuringProbation() != null;

        return contract.getContractType() != null &&
                contract.getPaymentType() != null &&
                contract.getWorkingDaysPerWeek() != null &&
                contract.getWorkingHoursPerWeek() != null &&
                (filledAfter || filledDuring);

    }

    private boolean isInventorySelected(Inventory inventory) {
//        return inventory != null &&
//                inventory.getHardwareItems() != null &&
//                !inventory.getHardwareItems().isEmpty();
        return inventory != null &&
                inventory.getHardwareItems() != null &&
                inventory.getHardwareItems().stream()
                        .anyMatch(item -> notBlank(item.getName()));
    }

    private boolean isInventoryNrFilled(Inventory inventory) {
        if (inventory == null || inventory.getHardwareItems() == null) return true; // ничего не проверяем

        // Названия оборудования, для которых нужно проверять inventoryNr
        Set<String> requiredTypes = Set.of("Laptop", "Dockingstation", "Monitor");

        return inventory.getHardwareItems().stream()
                .filter(item -> item.getName() != null && requiredTypes.contains(item.getName()))
                .allMatch(item -> notBlank(item.getInventoryNr()));
//        if (inventory == null || inventory.getHardwareItems() == null) return false;
//
//        return inventory.getHardwareItems().stream()
//                .allMatch(item -> notBlank(item.getInventoryNr()));
    }


    private boolean notBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private boolean isAccessPartFilledByHr(AccessData access) {
        return notBlank(access.getNameAbbreviation()) && notBlank(access.getPersonnelNumber());
    }

    private boolean isAccessPartFilledByKaufl(AccessData access) {
        return notBlank(access.getSapNumber());
    }

    private boolean isAccessPartFilledByIt(AccessData access) {
        return notBlank(access.getEmail()) && notBlank(access.getBusinessPhone());
    }

    private boolean isAccessDataFilled(AccessData access) {
        return isAccessPartFilledByHr(access)
                && isAccessPartFilledByKaufl(access)
                && isAccessPartFilledByIt(access);
    }

    @Override
    public BlockCompletionStatusDto getCompletionStatusByEmployeeId(Long employeeId) {
        EmployeeProfile profile = profileRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Not found"));

        EmployeeBlockStatusDto dto = buildStatusDto(profile);

        BlockCompletionStatusDto status = new BlockCompletionStatusDto();
        status.setPersonal(dto.isPersonalDataFilled());
        status.setCompany(dto.isCompanyDataFilled());
        status.setQualification(dto.isQualificationDataFilled());
        status.setFinance(dto.isFinanceDataFilled());

        boolean inventoryOk = dto.isInventoryDataFilled() && dto.isInventoryNrFilled();
        status.setInventory(inventoryOk);

        boolean accessOk = dto.isHrAccessFilled() && dto.isAccessDataFilled() && dto.isSapNumberFilled();
        status.setAccess(accessOk);

        return status;
    }

    @Override
    public List<EmployeeBlockStatusDto> getArchived() {
        return profileRepository.findByProcessingAbortedTrue().stream()
                .map(this::buildStatusDto)
                .toList();
    }



}



