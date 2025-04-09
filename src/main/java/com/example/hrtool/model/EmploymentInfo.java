package com.example.hrtool.model;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class EmploymentInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Person person;

    private String status;
    private String subStatus;

    @ManyToOne
    private Department department;

    @ManyToOne
    private Location location;

    private LocalDate startDate;
}
