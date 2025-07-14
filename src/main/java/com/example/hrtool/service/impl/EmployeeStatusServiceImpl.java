package com.example.hrtool.service.impl;

import com.example.hrtool.model.*;
import com.example.hrtool.repository.*;
import com.example.hrtool.service.EmployeeStatusService;


import com.example.hrtool.dto.EmployeeBlockStatusDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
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
        return profileRepository.findAll().stream()
                .map(this::buildStatusDto)
                .collect(Collectors.toList());
    }

//    @Override
//    public List<EmployeeBlockStatusDto> getAllStatus() {
//        return profileRepository.findAll().stream()
//                .map(profile -> {
//                    ContractInfo contract = contractInfoRepository.findById(profile.getId()).orElse(null);
//                    Inventory inventory = inventoryRepository.findById(profile.getId()).orElse(null);
//                    AccessData access = accessDataRepository.findById(profile.getId()).orElse(null);
//
//                    return mapToBlockStatusDto(profile, contract, inventory, access);
//                })
//                .collect(Collectors.toList());
//    }

    @Override
    public List<EmployeeBlockStatusDto> getStatusByRole(String role) {
        return profileRepository.findAll().stream()
                .map(this::buildStatusDto)
                .filter(dto -> dto.getCurrentStatus().equalsIgnoreCase(role))
                .collect(Collectors.toList());
    }

    @Override
    public List<EmployeeBlockStatusDto> getAdvancedFilteredStatus(String role, String name,
                                                                  Boolean personalData, Boolean companyData,
                                                                  Boolean qualificationData, Boolean financeData,
                                                                  Boolean inventoryData, Boolean accessData, Boolean sapNumber) {
        return getAllStatus().stream()
                .filter(dto -> role == null || dto.getCurrentStatus().equalsIgnoreCase(role))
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

//    @Override
//    public List<EmployeeBlockStatusDto> getAdvancedFilteredStatus(String role, String name,
//                                                                  Boolean personalData, Boolean companyData,
//                                                                  Boolean qualificationData, Boolean financeData,
//                                                                  Boolean inventoryData, Boolean accessData, Boolean sapNumber) {
//        return getAllStatus().stream()
//                .filter(dto -> role == null || dto.getCurrentStatus().equalsIgnoreCase(role))
//                .filter(dto -> name == null || dto.getFullName().toLowerCase().contains(name.toLowerCase()))
//                .filter(dto -> personalData == null || dto.isPersonalDataFilled() == personalData)
//                .filter(dto -> companyData == null || dto.isCompanyDataFilled() == companyData)
//                .filter(dto -> qualificationData == null || dto.isQualificationDataFilled() == qualificationData)
//                .filter(dto -> financeData == null || dto.isFinanceDataFilled() == financeData)
//                .filter(dto -> inventoryData == null || dto.isInventoryDataFilled() == inventoryData)
//                .filter(dto -> accessData == null || dto.isAccessDataFilled() == accessData)
//                .filter(dto -> sapNumber == null || dto.isSapNumberFilled() == sapNumber)
//                .toList();
//    }

    @Override
    public List<EmployeeBlockStatusDto> getFilteredStatus(Boolean filled, String status, String search) {
        return getAllStatus().stream()
                .filter(dto -> filled == null || blockMatch(dto, filled))
                .filter(dto -> status == null || dto.getCurrentStatus().equalsIgnoreCase(status))
                .filter(dto -> search == null || dto.getFullName().toLowerCase().contains(search.toLowerCase()))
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


//
//    @Override
//    public List<EmployeeBlockStatusDto> getFilteredStatus(Boolean personalData, Boolean companyData, Boolean qualificationData,
//                                                          Boolean financeData, Boolean inventoryData, Boolean accessData, Boolean sapNumber) {
//        return getAllStatus().stream()
//                .filter(dto -> personalData == null || dto.isPersonalDataFilled() == personalData)
//                .filter(dto -> companyData == null || dto.isCompanyDataFilled() == companyData)
//                .filter(dto -> qualificationData == null || dto.isQualificationDataFilled() == qualificationData)
//                .filter(dto -> financeData == null || dto.isFinanceDataFilled() == financeData)
//                .filter(dto -> inventoryData == null || dto.isInventoryDataFilled() == inventoryData)
//                .filter(dto -> accessData == null || dto.isAccessDataFilled() == accessData)
//                .filter(dto -> sapNumber == null || dto.isSapNumberFilled() == sapNumber)
//                .toList();
//    }

    private boolean blockMatch(EmployeeBlockStatusDto dto, boolean filled) {
        return dto.isPersonalDataFilled() == filled ||
                dto.isCompanyDataFilled() == filled ||
                dto.isQualificationDataFilled() == filled ||
                dto.isFinanceDataFilled() == filled ||
                dto.isInventoryDataFilled() == filled ||
                dto.isAccessDataFilled() == filled ||
                dto.isSapNumberFilled() == filled;
    }

    private EmployeeBlockStatusDto buildStatusDto(EmployeeProfile profile) {
        ContractInfo contract = contractInfoRepository.findById(profile.getId()).orElse(null);
        Inventory inventory = inventoryRepository.findById(profile.getId()).orElse(null);
        AccessData access = accessDataRepository.findById(profile.getId()).orElse(null);
        EmployeeBlockProgress progress = blockProgressRepository.findById(profile.getId()).orElse(null);

        EmployeeBlockStatusDto dto = new EmployeeBlockStatusDto();
        dto.setId(profile.getId());
        dto.setFullName(profile.getFirstName() + " " + profile.getLastName());

        dto.setPersonalDataFilled(isPersonalDataFilled(profile));
        dto.setCompanyDataFilled(isCompanyDataFilled(profile));
        dto.setQualificationDataFilled(isQualificationDataFilled(profile));
        dto.setFinanceDataFilled(contract != null && isFinanceDataFilled(contract));
        dto.setInventoryDataFilled(inventory != null && isInventoryDataFilled(inventory));
        dto.setAccessDataFilled(access != null && isAccessDataFilled(access));
        dto.setSapNumberFilled(access != null && notBlank(access.getSapNumber()));

        dto.setHrCompleted(progress != null && progress.getHrStatus() == COMPLETED);
        dto.setKlCompleted(progress != null && progress.getKaufStatus() == COMPLETED);
        dto.setItCompleted(progress != null && progress.getItStatus() == COMPLETED);
        dto.setAccessDataFilled(progress != null && progress.getAccessStatus() == COMPLETED);

        dto.setCurrentStatus(resolveStatus(dto));
        return dto;
    }

    private String resolveStatus(EmployeeBlockStatusDto dto) {
        if (!dto.isPersonalDataFilled() || !dto.isCompanyDataFilled()) return "Recruiting";

        if (!dto.isQualificationDataFilled() || !dto.isFinanceDataFilled() || !dto.isInventoryDataFilled())
            return "Bereichsleiter";

        if (dto.isQualificationDataFilled() && dto.isFinanceDataFilled() && !dto.isHrCompleted())
            return "HR";

        if (dto.isFinanceDataFilled() && !dto.isKlCompleted())
            return "KL";

        if (dto.isInventoryDataFilled() && dto.isPersonalDataFilled() && dto.isKlCompleted() && !dto.isItCompleted())
            return "IT";

        if (dto.isAccessDataFilled()) return "Complete";

        return "Unknown";
    }

    public void updateBlockStatus(Long employeeId) {
        EmployeeBlockProgress progress = blockProgressRepository.findById(employeeId)
                .orElse(new EmployeeBlockProgress());

        AccessData access = accessDataRepository.findById(employeeId).orElse(null);
        Inventory inventory = inventoryRepository.findById(employeeId).orElse(null);

        boolean hrDone = access != null &&
                notBlank(access.getNameAbbreviation()) &&
                notBlank(access.getPersonnelNumber());

        boolean klDone = access != null &&
                notBlank(access.getSapNumber());

        boolean itDone = access != null &&
                notBlank(access.getEmail()) &&
                notBlank(access.getBusinessPhone()) &&
                inventory != null &&
                inventory.getHardwareItems() != null &&
                !inventory.getHardwareItems().isEmpty();

        if (hrDone) progress.setHrStatus(EmployeeBlockProgress.BlockStatus.COMPLETED);
        if (klDone) progress.setKaufStatus(EmployeeBlockProgress.BlockStatus.COMPLETED);
        if (itDone) progress.setItStatus(EmployeeBlockProgress.BlockStatus.COMPLETED);

        if (hrDone && klDone && itDone) {
            progress.setAccessStatus(EmployeeBlockProgress.BlockStatus.COMPLETED);
        }

        progress.setEmployeeId(employeeId);
        blockProgressRepository.save(progress);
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
        return contract.getContractType() != null && contract.getPaymentType() != null && contract.getProbation() != null &&
                contract.getWorkingDaysPerWeek() != null && contract.getWorkingHoursPerWeek() != null &&
                contract.getFixedSalaryDuringProbation() != null && contract.getFixedSalaryAfterProbation() != null &&
                contract.getVariableSalaryDuringProbation() != null && contract.getVariableSalaryAfterProbation() != null &&
                contract.getBonusDuringProbation() != null && contract.getBonusAfterProbation() != null;
    }

    private boolean isInventoryDataFilled(Inventory inventory) {
        return inventory.getCommunication() != null && inventory.getHardwareItems() != null && !inventory.getHardwareItems().isEmpty();
    }

    private boolean isAccessDataFilled(AccessData access) {
        return notBlank(access.getNameAbbreviation()) && notBlank(access.getPersonnelNumber()) &&
                notBlank(access.getSapNumber()) && notBlank(access.getEmail()) && notBlank(access.getBusinessPhone());
    }

    private boolean notBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }

//    начиная от сюжа тут не понятно








}

//public class EmployeeStatusServiceImpl implements EmployeeStatusService {
//
//    private final EmployeeProfileRepository profileRepository;
//    private final ContractInfoRepository contractInfoRepository;
//    private final InventoryRepository inventoryRepository;
//    private final AccessDataRepository accessDataRepository;
//    private final EmployeeBlockProgressRepository blockProgressRepository;
//
//
//    @Override
//    public List<EmployeeBlockStatusDto> getStatusByRole(String role) {
//        List<EmployeeProfile> profiles = profileRepository.findAll(); // Получаем всех сотрудников
//
//        return profiles.stream()
//                .map(profile -> {
//                    ContractInfo contract = contractInfoRepository.findById(profile.getId()).orElse(null);
//                    Inventory inventory = inventoryRepository.findById(profile.getId()).orElse(null);
//                    AccessData access = accessDataRepository.findById(profile.getId()).orElse(null);
//
//                    EmployeeBlockStatusDto dto = new EmployeeBlockStatusDto();
//                    dto.setId(profile.getId());
//                    dto.setFullName(profile.getFirstName() + " " + profile.getLastName());
//
//                    // Проверка заполненности блоков
//                    dto.setPersonalDataFilled(isPersonalDataFilled(profile));
//                    dto.setCompanyDataFilled(isCompanyDataFilled(profile));
//                    dto.setQualificationDataFilled(isQualificationDataFilled(profile));
//                    dto.setFinanceDataFilled(contract != null && isFinanceDataFilled(contract));
//                    dto.setInventoryDataFilled(inventory != null && isInventoryDataFilled(inventory));
//                    dto.setAccessDataFilled(access != null && isAccessDataFilled(access));
//                    dto.setSapNumberFilled(access != null && dtoField(access.getSapNumber()));
//
//                    // Вычисление текущего статуса по логике
//                    String current = resolveStatus(profile, access, contract);
//                    dto.setCurrentStatus(current);
//
//                    return dto;
//                })
//                .filter(dto -> dto.getCurrentStatus().equalsIgnoreCase(role)) // Фильтрация по роли
//                .collect(Collectors.toList());
//    }
//
//    @Override
//    public List<EmployeeBlockStatusDto> getAdvancedFilteredStatus(String role, String name,
//                                                                  Boolean personalData, Boolean companyData,
//                                                                  Boolean qualificationData, Boolean financeData,
//                                                                  Boolean inventoryData, Boolean accessData, Boolean sapNumber) {
//        return getAllStatus().stream()
//                .filter(dto -> role == null || dto.getCurrentStatus().equalsIgnoreCase(role))
//                .filter(dto -> name == null || dto.getFullName().toLowerCase().contains(name.toLowerCase()))
//                .filter(dto -> personalData == null || dto.isPersonalDataFilled() == personalData)
//                .filter(dto -> companyData == null || dto.isCompanyDataFilled() == companyData)
//                .filter(dto -> qualificationData == null || dto.isQualificationDataFilled() == qualificationData)
//                .filter(dto -> financeData == null || dto.isFinanceDataFilled() == financeData)
//                .filter(dto -> inventoryData == null || dto.isInventoryDataFilled() == inventoryData)
//                .filter(dto -> accessData == null || dto.isAccessDataFilled() == accessData)
//                .filter(dto -> sapNumber == null || dto.isSapNumberFilled() == sapNumber)
//                .toList();
//    }
//
//
//
//    @Override
//    public List<EmployeeBlockStatusDto> getAllStatus() {
//        return profileRepository.findAll().stream()
//                .map(profile -> {
//                    ContractInfo contract = contractInfoRepository.findById(profile.getId()).orElse(null);
//                    Inventory inventory = inventoryRepository.findById(profile.getId()).orElse(null);
//                    AccessData access = accessDataRepository.findById(profile.getId()).orElse(null);
//
//                    return mapToBlockStatusDto(profile, contract, inventory, access);
//                })
//                .collect(Collectors.toList());
//    }
//
//
//    @Override
//    public List<EmployeeBlockStatusDto> getFilteredStatus(
//            Boolean filled,
//            String status,
//            String search
//    ) {
//        return getAllStatus().stream()
//                .filter(dto -> filled == null || blockMatch(dto, filled))
//                .filter(dto -> status == null || dto.getCurrentStatus().equalsIgnoreCase(status))
//                .filter(dto -> search == null || dto.getFullName().toLowerCase().contains(search.toLowerCase()))
//                .collect(Collectors.toList());
//    }
//
//    @Override
//    public List<EmployeeBlockStatusDto> getFilteredStatus(Boolean personalData, Boolean companyData, Boolean qualificationData,
//                                                          Boolean financeData, Boolean inventoryData, Boolean accessData, Boolean sapNumber) {
//        return getAllStatus().stream()
//                .filter(dto -> personalData == null || dto.isPersonalDataFilled() == personalData)
//                .filter(dto -> companyData == null || dto.isCompanyDataFilled() == companyData)
//                .filter(dto -> qualificationData == null || dto.isQualificationDataFilled() == qualificationData)
//                .filter(dto -> financeData == null || dto.isFinanceDataFilled() == financeData)
//                .filter(dto -> inventoryData == null || dto.isInventoryDataFilled() == inventoryData)
//                .filter(dto -> accessData == null || dto.isAccessDataFilled() == accessData)
//                .filter(dto -> sapNumber == null || dto.isSapNumberFilled() == sapNumber)
//                .toList();
//    }
//
//
//    private boolean blockMatch(EmployeeBlockStatusDto dto, boolean filled) {
//        return dto.isPersonalDataFilled() == filled ||
//                dto.isCompanyDataFilled() == filled ||
//                dto.isQualificationDataFilled() == filled ||
//                dto.isFinanceDataFilled() == filled ||
//                dto.isInventoryDataFilled() == filled ||
//                dto.isAccessDataFilled() == filled ||
//                dto.isSapNumberFilled() == filled;
//    }
//
//    private EmployeeBlockStatusDto mapToBlockStatusDto(
//            EmployeeProfile profile,
//            ContractInfo contract,
//            Inventory inventory,
//            AccessData access
//    ) {
//        EmployeeBlockStatusDto dto = new EmployeeBlockStatusDto();
//        dto.setId(profile.getId());
//        dto.setFullName(profile.getFirstName() + " " + profile.getLastName());
//
//        // Проверка блоков
//        dto.setPersonalDataFilled(isPersonalDataFilled(profile));
//        dto.setCompanyDataFilled(isCompanyDataFilled(profile));
//        dto.setQualificationDataFilled(isQualificationDataFilled(profile));
//        dto.setFinanceDataFilled(isFinanceDataFilled(contract));
//        dto.setInventoryDataFilled(isInventoryDataFilled(inventory));
//        dto.setAccessDataFilled(isAccessDataFilled(access));
//        dto.setSapNumberFilled(access != null && notBlank(access.getSapNumber()));
//        dto.setHrCompleted(progress != null && progress.getHrStatus() == COMPLETED);
//        dto.setKlCompleted(progress != null && progress.getKlStatus() == COMPLETED);
//        dto.setItCompleted(progress != null && progress.getItStatus() == COMPLETED);
//        dto.setAccessFinalCompleted(progress != null && progress.getAccessFinalStatus() == COMPLETED);
//
//
//        dto.setCurrentStatus(resolveStatus(dto));
//        return dto;
//    }
//
//    private boolean isPersonalDataFilled(EmployeeProfile profile) {
//        return notBlank(profile.getFirstName()) &&
//                notBlank(profile.getLastName()) &&
//                profile.getGender() != null &&
//                profile.getBirthDate() != null &&
//                notBlank(profile.getResidence()) &&
//                notBlank(profile.getStreet()) &&
//                notBlank(profile.getHouseNumber()) &&
//                notBlank(profile.getPostalCode()) &&
//                notBlank(profile.getPhonePrivate());
//    }
//
//    private boolean isCompanyDataFilled(EmployeeProfile profile) {
//        return profile.getStatus() != null &&
//                profile.getDepartment() != null &&
//                profile.getStartDate() != null &&
//                profile.getLocation() != null;
//    }
//
//    private boolean isQualificationDataFilled(EmployeeProfile profile) {
//        return profile.getPosition() != null &&
//                profile.getCertifications() != null && !profile.getCertifications().isEmpty();
//    }
//
//    private boolean isFinanceDataFilled(ContractInfo contract) {
//        return contract != null &&
//                contract.getContractType() != null &&
//                contract.getPaymentType() != null &&
//                contract.getProbation() != null &&
//                contract.getWorkingDaysPerWeek() != null &&
//                contract.getWorkingHoursPerWeek() != null &&
//                contract.getFixedSalaryDuringProbation() != null &&
//                contract.getFixedSalaryAfterProbation() != null &&
//                contract.getVariableSalaryDuringProbation() != null &&
//                contract.getVariableSalaryAfterProbation() != null &&
//                contract.getBonusDuringProbation() != null &&
//                contract.getBonusAfterProbation() != null;
//    }
//
//    private boolean isInventoryDataFilled(Inventory inventory) {
//        return inventory != null &&
//                inventory.getCommunication() != null &&
//                inventory.getHardwareItems() != null && !inventory.getHardwareItems().isEmpty();
//    }
//
//    private boolean isAccessDataFilled(AccessData access) {
//        return access != null &&
//                notBlank(access.getNameAbbreviation()) &&
//                notBlank(access.getPersonnelNumber()) &&
//                notBlank(access.getSapNumber()) &&
//                notBlank(access.getEmail()) &&
//                notBlank(access.getBusinessPhone());
//    }
//
//    private boolean dtoField(Object o) {
//        if (o instanceof String s) return s != null && !s.isBlank();
//        if (o instanceof Collection<?> c) return c != null && !c.isEmpty();
//        return o != null;
//    }
//
//    private boolean notBlank(String value) {
//        return value != null && !value.trim().isEmpty();
//    }
//
//    private String resolveStatus(EmployeeBlockStatusDto dto) {
//        if (!dto.isPersonalDataFilled() || !dto.isCompanyDataFilled()) return "Recruiting";
//        if (!dto.isQualificationDataFilled()) return "Bereichsleiter";
//        if (!dto.isAccessDataFilled()) return "IT";
//        if (!dto.isSapNumberFilled()) return "KL";
//        return "Complete";
//    }
//
//    // Статус по ролям
//    private String resolveStatus(EmployeeProfile p, AccessData access, ContractInfo contract) {
//        if (!isPersonalDataFilled(p) || !isCompanyDataFilled(p)) return "Recruiting";
//        if (access == null || !dtoField(access.getPersonnelNumber()) || !dtoField(access.getNameAbbreviation())) return "HR";
//        if (access == null || !dtoField(access.getEmail()) || !dtoField(access.getBusinessPhone())) return "IT";
//        if (access == null || !dtoField(access.getSapNumber())) return "KL";
//        if (!isQualificationDataFilled(p)) return "Bereichsleiter";
//        return "Complete";
//    }
//
//    public List<EmployeeBlockStatusDto> getStartedNotCompletedForRole(String role) {
//        List<EmployeeProfile> profiles = profileRepository.findAll();
//        return profiles.stream()
//                .map(p -> {
//                    EmployeeBlockProgress progress = blockProgressRepository.findById(p.getId()).orElse(null);
//                    if (progress == null) return null;
//
//                    boolean relevant = switch (role.toLowerCase()) {
//                        case "recruiting" -> progress.getPersonalStatus() == EmployeeBlockProgress.BlockStatus.STARTED;
//                        case "bereichsleiter" -> progress.getQualificationStatus() == EmployeeBlockProgress.BlockStatus.STARTED;
//                        case "it" -> progress.getInventoryStatus() == EmployeeBlockProgress.BlockStatus.STARTED;
//                        case "hr" -> progress.getAccessStatus() == EmployeeBlockProgress.BlockStatus.STARTED;
//                        case "kl" -> progress.getSapStatus() == EmployeeBlockProgress.BlockStatus.STARTED;
//                        default -> false;
//                    };
//
//                    boolean completed = switch (role.toLowerCase()) {
//                        case "recruiting" -> progress.getPersonalStatus() == EmployeeBlockProgress.BlockStatus.COMPLETED;
//                        case "bereichsleiter" -> progress.getQualificationStatus() == EmployeeBlockProgress.BlockStatus.COMPLETED;
//                        case "it" -> progress.getInventoryStatus() == EmployeeBlockProgress.BlockStatus.COMPLETED;
//                        case "hr" -> progress.getAccessStatus() == EmployeeBlockProgress.BlockStatus.COMPLETED;
//                        case "kl" -> progress.getSapStatus() == EmployeeBlockProgress.BlockStatus.COMPLETED;
//                        default -> true;
//                    };
//
//                    if (!relevant || completed) return null;
//
//                    ContractInfo contract = contractInfoRepository.findById(p.getId()).orElse(null);
//                    Inventory inventory = inventoryRepository.findById(p.getId()).orElse(null);
//                    AccessData access = accessDataRepository.findById(p.getId()).orElse(null);
//                    return mapToBlockStatusDto(p, contract, inventory, access);
//                })
//                .filter(e -> e != null)
//                .collect(Collectors.toList());
//    }

//    blockProgressService.markStarted(employeeId, "personal"); // при открытии формы
//    blockProgressService.markCompleted(employeeId, "personal"); // при сохранении





//    private final Random random = new Random();
//
////    @Override
////    public List<EmployeeBlockStatusDto> getAllStatus() {
////        return profileRepository.findAll().stream()
////                .map(profile -> {
////                    ContractInfo contract = profile.getContractInfo(); // предполагаем наличие связи
////                    Inventory inventory = profile.getInventory();
////                    AccessData access = profile.getAccessData();
////
////                    return mapToBlockStatusDto(profile, contract, inventory, access);
////                })
////                .collect(Collectors.toList());
////    }
//
//    @Override
//    public List<EmployeeBlockStatusDto> getAllStatus() {
//        List<EmployeeBlockStatusDto> list = new ArrayList<>();
//        for (long i = 1; i <= 10; i++) {
//            EmployeeBlockStatusDto dto = new EmployeeBlockStatusDto();
//            dto.setId(i);
//            dto.setFullName("Employee " + i);
//            dto.setPersonalDataFilled(random.nextBoolean());
//            dto.setCompanyDataFilled(random.nextBoolean());
//            dto.setQualificationDataFilled(random.nextBoolean());
//            dto.setFinanceDataFilled(random.nextBoolean());
//            dto.setInventoryDataFilled(random.nextBoolean());
//            dto.setAccessDataFilled(random.nextBoolean());
//            dto.setSapNumberFilled(random.nextBoolean());
//
//            // Примерные статусы
//            String[] statuses = {"Recruiting", "Bereichsleiter", "HR", "IT", "KL", "Complete"};
//            dto.setCurrentStatus(statuses[random.nextInt(statuses.length)]);
//
//            list.add(dto);
//        }
//        return list;
//    }
//
//    @Override
//    public EmployeeProfileDto mapToDto(
//            EmployeeProfile profile,
//            ContractInfo contractInfo,
//            Inventory inventory,
//            AccessData accessData
//    ) {
//        EmployeeProfileDto dto = new EmployeeProfileDto();
//
//        // Persönliche Daten
//        dto.setId(profile.getId());
//        dto.setFirstName(profile.getFirstName());
//        dto.setLastName(profile.getLastName());
//        dto.setGender(profile.getGender() != null ? profile.getGender().name() : null);
//        dto.setBirthDate(profile.getBirthDate() != null ? profile.getBirthDate().toString() : null);
//        dto.setResidence(profile.getResidence());
//        dto.setPhonePrivate(profile.getPhonePrivate());
//        dto.setDegree(profile.getDegree() != null ? profile.getDegree().name() : null);
//
//        // Betriebliche Daten
//        dto.setStatus(profile.getStatus() != null ? profile.getStatus().name() : null);
//        dto.setSubStatus(profile.getSubStatus() != null ? profile.getSubStatus().name() : null);
//        dto.setDepartmentId(profile.getDepartment() != null ? profile.getDepartment().getId() : null);
//        dto.setLocationId(profile.getLocation() != null ? profile.getLocation().getId() : null);
//        dto.setCreatedById(profile.getCreatedBy() != null ? profile.getCreatedBy().getId() : null);
//
//        // Qualifizierende Daten
//        dto.setPositionId(profile.getPosition() != null ? profile.getPosition().getId() : null);
//        dto.setCertificationIds(
//                profile.getCertifications() != null
//                        ? profile.getCertifications().stream().map(Certification::getId).toList()
//                        : null
//        );
//
//        // Kaufmännische Daten (если есть контракт)
//        if (contractInfo != null) {
//            dto.setContractType(contractInfo.getContractType() != null ? contractInfo.getContractType().name() : null);
//            dto.setPaymentType(contractInfo.getPaymentType() != null ? contractInfo.getPaymentType().name() : null);
//            dto.setProbation(contractInfo.getProbation() != null ? contractInfo.getProbation().name() : null);
//            dto.setSalaryMatrix(contractInfo.getSalaryMatrix());
//            dto.setWorkingHoursPerWeek(contractInfo.getWorkingHoursPerWeek());
//            dto.setWorkingDaysPerWeek(contractInfo.getWorkingDaysPerWeek() != null ? contractInfo.getWorkingDaysPerWeek().name() : null);
//        }
//
//        // Inventardaten (если есть)
//        if (inventory != null) {
//            dto.setCommunication(inventory.getCommunication() != null ? inventory.getCommunication().name() : null);
//            dto.setHardware(inventory.getHardware());
//            dto.setSoftware(inventory.getSoftware());
//        }
//
//        // Zugangsdaten (если есть)
//        if (accessData != null) {
//            dto.setBusinessPhone(accessData.getBusinessPhone());
//            dto.setEmail(accessData.getEmail());
//            dto.setNameAbbreviation(accessData.getNameAbbreviation());
//            dto.setPersonnelNumber(accessData.getPersonnelNumber());
//            dto.setSapNumber(accessData.getSapNumber());
//        }
//
//        return dto;
//    }
//
//
//    @Override
//    public String resolveStatus(EmployeeProfile profile) {
//        if (!dtoField(profile.getFirstName()) || !dtoField(profile.getPhonePrivate())) return "Recruiting";
//        if (!dtoField(profile.getPhonePrivate()) || !dtoField(profile.getNameAbbreviation())) return "HR";
//        if (!dtoField(profile.getEmail()) || !dtoField(profile.getPhonePrivate())) return "IT";
//
//        //if (!dtoField(profile.getSapNumber())) return "KL";
//        // 5. Bereichsleiter — ждёт сертификации
//        if (!dtoField(profile.getCertifications())) return "Bereichsleiter";
//        return "Complete";
//    }
//
//    @Override
//    public boolean dtoField(Object value) {
//        if (value instanceof String) return value != null && !((String) value).isBlank();
//        if (value instanceof List) return value != null && !((List<?>) value).isEmpty();
//        return value != null;
//    }




