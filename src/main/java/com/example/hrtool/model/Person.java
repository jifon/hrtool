package com.example.hrtool.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Person {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private LocalDate birthDate;
    private String residence;
    private String privatePhone;

    @Enumerated(EnumType.STRING)
    private Degree degree;

    // getters and setters
}