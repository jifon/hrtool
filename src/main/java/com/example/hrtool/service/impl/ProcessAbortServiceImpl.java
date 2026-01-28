package com.example.hrtool.service.impl;

import com.example.hrtool.exception.ModelNotFoundException;
import com.example.hrtool.model.*;
import com.example.hrtool.model.enums.AbortState;
import com.example.hrtool.repository.*;
import com.example.hrtool.service.ProcessAbortService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import static com.example.hrtool.model.EmployeeBlockProgress.BlockStatus.COMPLETED;

@Service
@RequiredArgsConstructor
public class ProcessAbortServiceImpl implements ProcessAbortService {

    private final EmployeeProfileRepository profileRepository;
    private final SystemUserRepository userRepository;

    private final ContractInfoRepository contractInfoRepository;
    private final InventoryRepository inventoryRepository;
    private final AccessDataRepository accessDataRepository;
    private final EmployeeBlockProgressRepository blockProgressRepository;

    // abbrechen/initiieren dürfen nur HR, Recruiting, Fachabteilung (= BEREICHSLEITER)
    private static final EnumSet<SystemUser.Role> ROLES_ALLOWED_TO_START_ABORT =
            EnumSet.of(SystemUser.Role.HR, SystemUser.Role.RECRUITING, SystemUser.Role.BEREICHSLEITER);

    @Override
    @Transactional
    public void startAbort(Long employeeId, String roleUpper, Long userId) {
        EmployeeProfile profile = profileRepository.findById(employeeId)
                .orElseThrow(() -> new ModelNotFoundException("EmployeeProfile not found: " + employeeId));

        SystemUser.Role role = parseRole(roleUpper);

        // Уже архив -> нельзя
        if (profile.isProcessingAborted() || profile.getAbortState() == AbortState.DONE) {
            throw new IllegalStateException("Process already aborted/archived");
        }

        // Только определённые роли могут инициировать Abbruch
        if (!ROLES_ALLOWED_TO_START_ABORT.contains(role)) {
            throw new IllegalStateException("Abort start not allowed for role: " + role);
        }

        // Уже в IN_PROGRESS — повторный клик игнорируем (идемпотентно)
        if (profile.getAbortState() == AbortState.IN_PROGRESS) {
            return;
        }

        // инициатор
        SystemUser initiator = null;
        if (userId != null) {
            initiator = userRepository.findById(userId)
                    .orElseThrow(() -> new ModelNotFoundException("SystemUser not found: " + userId));
        }

        // роли, которые должны подтвердить (beteiligt bis jetzt)
        Set<SystemUser.Role> requiredRoles = computeRequiredRolesUpToNow(employeeId);

        // safety: инициатор точно участвует
        requiredRoles.add(role);

        // старт Abbruch
        profile.setAbortState(AbortState.IN_PROGRESS);
        profile.setAbortInitiatedAt(LocalDateTime.now());
        profile.setAbortInitiatedBy(initiator);

        // ВАЖНО: НЕ ставим processingAborted=true здесь!
        profile.setProcessingAborted(false);

        // Сохраняем required/confirmed
        profile.setAbortRequiredRoles(requiredRoles);

        Set<SystemUser.Role> confirmed = new HashSet<>();
        confirmed.add(role); // инициатор подтверждает сразу
        profile.setAbortConfirmedRoles(confirmed);

        // ⚠️ Если у тебя поле abortedBy исторически означает “кто начал отмену” — можно включить:
        // profile.setAbortedBy(initiator);

        profileRepository.save(profile);
    }

    @Override
    @Transactional
    public void confirmAbort(Long employeeId, String roleUpper) {
        EmployeeProfile profile = profileRepository.findById(employeeId)
                .orElseThrow(() -> new ModelNotFoundException("EmployeeProfile not found: " + employeeId));

        SystemUser.Role role = parseRole(roleUpper);

        // подтверждение возможно только когда IN_PROGRESS
        if (profile.getAbortState() != AbortState.IN_PROGRESS || profile.isProcessingAborted()) {
            throw new IllegalStateException("Abort is not in progress");
        }

        Set<SystemUser.Role> required = profile.getAbortRequiredRoles() != null
                ? new HashSet<>(profile.getAbortRequiredRoles())
                : new HashSet<>();

        Set<SystemUser.Role> confirmed = profile.getAbortConfirmedRoles() != null
                ? new HashSet<>(profile.getAbortConfirmedRoles())
                : new HashSet<>();

        // подтверждать могут только required роли (те, кто был beteiligt)
        if (!required.contains(role)) {
            throw new IllegalStateException("Role is not required to confirm abort: " + role);
        }

        // если уже подтверждал — идемпотентно
        if (confirmed.contains(role)) {
            return;
        }

        confirmed.add(role);
        profile.setAbortConfirmedRoles(confirmed);

        // если все required подтвердили — fertig abgebrochen (архив)
        if (confirmed.containsAll(required)) {
            profile.setAbortState(AbortState.DONE);
            profile.setProcessingAborted(true);
            profile.setAbortFinalizedAt(LocalDateTime.now());
        }

        profileRepository.save(profile);
    }

    // -------------------------- helpers --------------------------

    private SystemUser.Role parseRole(String roleUpper) {
        if (roleUpper == null || roleUpper.isBlank()) {
            throw new IllegalArgumentException("Role is required");
        }
        try {
            return SystemUser.Role.valueOf(roleUpper.trim().toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException("Unknown role: " + roleUpper);
        }
    }

    /**
     * "Beteiligt bis zu diesem Zeitpunkt" (Andreas).
     * В проекте нет отдельной истории участия, поэтому вычисляем по текущему состоянию данных и assignments.
     */
    private Set<SystemUser.Role> computeRequiredRolesUpToNow(Long employeeId) {
        EmployeeProfile profile = profileRepository.findById(employeeId)
                .orElseThrow(() -> new ModelNotFoundException("EmployeeProfile not found: " + employeeId));

        ContractInfo contract = contractInfoRepository.findByEmployeeId(employeeId).orElse(null);
        Inventory inventory = inventoryRepository.findByEmployee_Id(employeeId).orElse(null);
        AccessData access = accessDataRepository.findAccessDataByEmployeeId(employeeId).orElse(null);
        EmployeeBlockProgress progress = blockProgressRepository.findById(employeeId).orElse(null);

        boolean personalFilled = isPersonalDataFilled(profile);
        boolean companyFilled = isCompanyDataFilled(profile);
        boolean qualificationFilled = isQualificationDataFilled(profile);
        boolean financeFilled = contract != null && isFinanceDataFilled(contract);
        boolean inventorySelected = isInventorySelected(inventory);

        boolean hrFilled = access != null && isAccessPartFilledByHr(access);
        boolean klFilled = access != null && isAccessPartFilledByKaufl(access);
        boolean itFilled = access != null && isAccessPartFilledByIt(access);

        Set<SystemUser.Role> required = new HashSet<>();

        // Recruiting всегда считается beteiligt (процесс стартует там)
        required.add(SystemUser.Role.RECRUITING);

        // Bereichsleiter beteiligt если Recruiting этап пройден или есть признаки его блоков
        if ((personalFilled && companyFilled) || qualificationFilled || financeFilled || inventorySelected) {
            required.add(SystemUser.Role.BEREICHSLEITER);
        }

        // HR — если уже назначали/заполняли
        if ((progress != null && progress.isAssignedToHr())
                || hrFilled
                || (progress != null && progress.isHrStatusCompleted())) {
            required.add(SystemUser.Role.HR);
        }

        // KL — если уже назначали/заполняли
        if ((progress != null && progress.isAssignedToKaufl())
                || klFilled
                || (progress != null && progress.isKaufStatusCompleted())) {
            required.add(SystemUser.Role.KL);
        }

        // IT — если уже назначали/заполняли
        if ((progress != null && progress.isAssignedToIt())
                || itFilled
                || (progress != null && progress.getItStatus() == COMPLETED)) {
            required.add(SystemUser.Role.IT);
        }

        return required;
    }

    // ---- те же проверки, что у тебя в EmployeeStatusServiceImpl ----

    private boolean isPersonalDataFilled(EmployeeProfile profile) {
        return notBlank(profile.getFirstName())
                && notBlank(profile.getLastName())
                && profile.getGender() != null
                && profile.getBirthDate() != null
                && notBlank(profile.getResidence())
                && notBlank(profile.getStreet())
                && notBlank(profile.getHouseNumber())
                && notBlank(profile.getPostalCode())
                && notBlank(profile.getPhonePrivate());
    }

    private boolean isCompanyDataFilled(EmployeeProfile profile) {
        return profile.getStatus() != null
                && profile.getDepartment() != null
                && profile.getStartDate() != null
                && profile.getLocation() != null;
    }

    private boolean isQualificationDataFilled(EmployeeProfile profile) {
        return profile.getPosition() != null
                && profile.getCertifications() != null
                && !profile.getCertifications().isEmpty();
    }

    private boolean isFinanceDataFilled(ContractInfo contract) {
        boolean filledAfter = contract.getFixedSalaryAfterProbation() != null
                && contract.getVariableSalaryAfterProbation() != null
                && contract.getBonusAfterProbation() != null;

        boolean filledDuring = contract.getFixedSalaryDuringProbation() != null
                && contract.getVariableSalaryDuringProbation() != null
                && contract.getBonusDuringProbation() != null;

        return contract.getContractType() != null
                && contract.getPaymentType() != null
                && contract.getWorkingDaysPerWeek() != null
                && contract.getWorkingHoursPerWeek() != null
                && (filledAfter || filledDuring);
    }

    private boolean isInventorySelected(Inventory inventory) {
        return inventory != null
                && inventory.getHardwareItems() != null
                && inventory.getHardwareItems().stream().anyMatch(item -> notBlank(item.getName()));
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

    private boolean notBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }
}
