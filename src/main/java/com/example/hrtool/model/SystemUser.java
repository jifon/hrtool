package com.example.hrtool.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "system_users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemUser {

    // generator muss einzigartig sein, damit die IDs auch wirklich sequentiell hoch gezählt werden.
    // wenn das Gleiche im hr Backend der Fall ist, kann sicher gegangen werden, dass alle IDs einzigartig, aber für die gleichen Personen gleich sind
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "accountGenerator")
    @Column(nullable = false, updatable = false)
    private Long id;

    private String email;
    private String fullName;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Column(nullable = false)
    private String password;

    private boolean active;

    @ManyToMany
    @JoinTable(
            name = "user_processed_employees",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "employee_id")
    )
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<EmployeeProfile> processedEmployees = new HashSet<>();



    public enum Role {
        OTHERS, HR, RECRUITING, BEREICHSLEITER, IT, KL, MARKETING, ADMIN
    }
}
