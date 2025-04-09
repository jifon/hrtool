package com.example.hrtool.model;

import jakarta.persistence.*;

@Entity
public class Qualification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Person person;

    @ManyToOne
    private Position position;

    private String teamLeadTitle;

    @ManyToOne
    private Certification certification;
}

