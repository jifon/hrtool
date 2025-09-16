package com.example.hrtool.model.options;

import jakarta.persistence.*;

@Entity
public class SubStatusOption {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private String value;

    @ManyToOne
    @JoinColumn(name = "status_id") // внешний ключ
    private StatusOption parentStatus;
}

