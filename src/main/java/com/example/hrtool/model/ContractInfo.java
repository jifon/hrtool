package com.example.hrtool.model;

import com.example.hrtool.model.enums.*;
import com.example.hrtool.model.options.ProbezeitOption;
import com.example.hrtool.model.options.VertragsartOption;
import com.example.hrtool.model.options.VertragstypOption;
import com.example.hrtool.model.options.WorkDaysOption;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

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

    @ManyToOne
    private VertragstypOption contractType;

    @ManyToOne
    private VertragsartOption paymentType;

    @ManyToOne
    private ProbezeitOption probation;

    private Integer workingHoursPerWeek;

    @ManyToOne
    private WorkDaysOption workingDaysPerWeek;

    private Boolean companyCar;

    @Column(nullable = true)
    private Integer compensationLevel; // 1 oder 2

    private BigDecimal fixedSalaryStage1;
    private BigDecimal variableSalaryStage1;
    private BigDecimal bonusStage1;

    private BigDecimal fixedSalaryStage2;
    private BigDecimal variableSalaryStage2;
    private BigDecimal bonusStage2;

    @Column(nullable = false)
    private boolean contractSent = false;

    @Column(nullable = false)
    private boolean contractSigned = false;

    @Column(nullable = true)
    private LocalDate stage2StartDate;

}
