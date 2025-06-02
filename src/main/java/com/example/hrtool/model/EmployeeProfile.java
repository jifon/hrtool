package com.example.hrtool.model;


import com.example.hrtool.model.enums.Degree;
import com.example.hrtool.model.enums.Gender;
import com.example.hrtool.model.enums.Status;
import com.example.hrtool.model.enums.SubStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(nullable = false, updatable = false)
    private Long id;

    private String firstName;
    private String lastName;

    private String email;
    private String nameAbbreviation;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private LocalDate birthDate;
    private String residence;
    private String phonePrivate;
    private String linkedinUrl;

    @Enumerated(EnumType.STRING)
    private Degree degree;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Enumerated(EnumType.STRING)
    private SubStatus subStatus;

    @ManyToOne
    private Department department;

    @ManyToOne
    private Location location;

    @ManyToOne
    private SystemUser createdBy;

    @ManyToOne
    @JoinColumn(name = "position_id")
    private Position position;

    private String postalCode;
    private String street;
    private String houseNumber;

    private LocalDate startDate;


    @ManyToMany
    @JoinTable(
            name = "employee_certifications",
            joinColumns = @JoinColumn(name = "employee_id"),
            inverseJoinColumns = @JoinColumn(name = "certification_id")
    )
    private Set<Certification> certifications;

}

