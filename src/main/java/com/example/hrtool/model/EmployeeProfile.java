package com.example.hrtool.model;


import com.example.hrtool.model.enums.Status;
import com.example.hrtool.model.enums.SubStatus;
import com.example.hrtool.model.options.DegreeOption;
import com.example.hrtool.model.options.GenderOption;
import com.fasterxml.jackson.annotation.JsonIgnore;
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

    @Column(name = "current_assigned_role")
    private String currentAssignedRole;


    private String firstName;
    private String lastName;

    private String email;
    private String nameAbbreviation;

//    @Enumerated(EnumType.STRING)
//    private Gender gender;

    @ManyToOne
    private GenderOption gender;


    private LocalDate birthDate;
    private String residence;
    private String phonePrivate;
    private String linkedinUrl;

    @ManyToOne
    private DegreeOption degree;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Enumerated(EnumType.STRING)
    private SubStatus subStatus;

    @ManyToOne
    private Department department;

    @ManyToOne
    private Location location;

    @ManyToOne
    @JsonIgnore
    private SystemUser createdBy;

    @ManyToOne
    @JoinColumn(name = "position_id")
    private Position position;

    private String postalCode;
    private String street;
    private String houseNumber;
    private String titleIfTeamLead;

    private LocalDate startDate;

    @ManyToOne
    @JsonIgnore
    private SystemUser currentlyProcessedBy; // кто сейчас обрабатывает

    @ManyToOne
    @JsonIgnore
    private SystemUser abortedBy; // кто abbrechnen (или null)

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean processingAborted; // текущая обработка была прервана (не успешно завершена)



    @ManyToMany
    @JoinTable(
            name = "employee_certifications",
            joinColumns = @JoinColumn(name = "employee_id"),
            inverseJoinColumns = @JoinColumn(name = "certification_id")
    )
    private Set<Certification> certifications;

}

