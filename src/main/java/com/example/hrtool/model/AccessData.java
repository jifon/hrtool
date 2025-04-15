package com.example.hrtool.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccessData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private EmployeeProfile employee;

    private String nameAbbreviation;
    private String personnelNumber;
    private String sapNumber;
    private String email;
    private String businessPhone;
}

