package com.example.hrtool.model;

import jakarta.persistence.*;

@Entity
public class AccessData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Person person;

    private String nameAbbreviation;
    private String personnelNumber;
    private String sapNumber;
    private String email;
    private String businessPhone;
}
