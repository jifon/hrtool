package com.example.hrtool.service;

import com.example.hrtool.dto.EmployeeBlockStatusDto;
import com.example.hrtool.model.EmployeeProfile;
import com.example.hrtool.model.enums.AbortState;
import com.example.hrtool.model.enums.ProcessStep;

import java.util.HashSet;
import java.util.Set;

public class ProcessStateResolver {


    public static Set<ProcessStep> resolve(EmployeeProfile e,
                                           EmployeeBlockStatusDto dto) {

        // 1️⃣ Abort всегда имеет приоритет
        if (e.getAbortState() == AbortState.DONE) {
            return single(ProcessStep.ABORTED);
        }

        // 2️⃣ Recruiting
        if (!e.isRecruitingCompleted()) {
            return single(ProcessStep.RECRUITING);
        }

        // 3️⃣ Bereichsleiter
        if (!e.isBereichsleiterCompleted()) {
            return single(ProcessStep.BEREICHSLEITER);
        }

        // 4️⃣ HR и KAUFL могут быть активны параллельно

        Set<ProcessStep> parallel = new HashSet<>();

        // HR может работать только если Qualification + Finance готовы
        if (!e.isHrCompleted()
                && dto.isQualificationDataFilled()
                && dto.isFinanceDataFilled()) {

            parallel.add(ProcessStep.HR);
        }

        // Kaufl может работать если Finance готов
        if (!e.isKlCompleted()
                && dto.isFinanceDataFilled()) {

            parallel.add(ProcessStep.KAUFL);
        }

        if (!parallel.isEmpty()) {
            return parallel;
        }

        // 5️⃣ IT — строго последний этап

        boolean itAllowed =
                dto.isPersonalDataFilled()       // Personal готов
                        && dto.isInventoryDataFilled()  // Hardware выбран
                        && dto.isSapNumberFilled();     // SAP заполнен

        if (!e.isItCompleted() && itAllowed) {
            return single(ProcessStep.IT);
        }

        // 6️⃣ Всё завершено
        return single(ProcessStep.DONE);
    }

    private static Set<ProcessStep> single(ProcessStep step) {
        Set<ProcessStep> set = new HashSet<>();
        set.add(step);
        return set;
    }
}

