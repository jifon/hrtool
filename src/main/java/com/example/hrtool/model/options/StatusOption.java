package com.example.hrtool.model.options;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class StatusOption {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(unique = true, nullable = false)
    private String value;

    @OneToMany(mappedBy = "parentStatus", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SubStatusOption> subStatuses;
}
