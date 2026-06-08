package com.example.hrtool.dto;


import com.example.hrtool.model.EmployeeProfile;
import com.example.hrtool.model.enums.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ContractInfoDto {
    private Long id;
    private Long employeeId;
    private Long contractTypeId;
    private Long paymentTypeId;
    private Long probationId;
    private Integer workingHoursPerWeek;
    private Long workingDaysPerWeekId;

    private Boolean companyCar;

    private Integer compensationLevel;

    private BigDecimal fixedSalaryStage1;
    private BigDecimal variableSalaryStage1;
    private BigDecimal bonusStage1;

    private BigDecimal fixedSalaryStage2;
    private BigDecimal variableSalaryStage2;
    private BigDecimal bonusStage2;
    private boolean contractSent;
    private boolean contractSigned;
    private LocalDate stage2StartDate;
}
