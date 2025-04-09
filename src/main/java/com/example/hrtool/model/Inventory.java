package com.example.hrtool.model;

import jakarta.persistence.*;

@Entity
public class Inventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Person person;

    private String communication;

    @Column(columnDefinition = "jsonb")
    private String hardware;

    @Column(columnDefinition = "jsonb")
    private String software;
}
