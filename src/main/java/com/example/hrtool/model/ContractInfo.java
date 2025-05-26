package com.example.hrtool.model;

import com.example.hrtool.model.enums.*;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContractInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(nullable = false, updatable = false)
    private Long id;

    @OneToOne
    private EmployeeProfile employee;

    @Enumerated(EnumType.STRING)
    private Vertragstyp contractType;

    @Enumerated(EnumType.STRING)
    private Vertragsart paymentType;

    @Enumerated(EnumType.STRING)
    private Probezeit probation;

    @Column(columnDefinition = "jsonb")
    private String salaryMatrix;

    private Integer workingHoursPerWeek;

    @Enumerated(EnumType.STRING)
    private WorkDays workingDaysPerWeek;
}
