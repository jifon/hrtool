package com.example.hrtool.dto;


import com.example.hrtool.model.enums.*;
import lombok.Data;

@Data
public class ContractInfoDto {
    private Long id;
    private Long employeeId;
    private Vertragstyp contractType;
    private Vertragsart paymentType;
    private Probezeit probation;
    private String salaryMatrix;
    private Integer workingHoursPerWeek;
    private WorkDays workingDaysPerWeek;
}
