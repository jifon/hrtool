package com.example.hrtool.model;

import com.example.hrtool.model.enums.CommunicationType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(nullable = false, updatable = false)
    private Long id;

    @OneToOne
    private EmployeeProfile employee;

    @Enumerated(EnumType.STRING)
    private CommunicationType communication;

    @Column(columnDefinition = "jsonb")
    private String hardware;

    @Column(columnDefinition = "jsonb")
    private String software;
}

