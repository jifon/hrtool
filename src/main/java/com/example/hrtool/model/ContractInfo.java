package com.example.hrtool.model;

import jakarta.persistence.*;

@Entity
public class ContractInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Person person;

    private String contractType;
    private String paymentType;
    private boolean probation;

    @Column(columnDefinition = "jsonb")
    private String salaryMatrix;

    private Integer workingHoursPerWeek;
    private Integer workingDaysPerWeek;
}

