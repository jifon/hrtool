package com.example.hrtool.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeBlockProgress {

    @Id
    private Long employeeId;

    @Enumerated(EnumType.STRING)
    private BlockStatus hrStatus = BlockStatus.STARTED;

    @Enumerated(EnumType.STRING)
    private BlockStatus kaufStatus = BlockStatus.STARTED;

    @Enumerated(EnumType.STRING)
    private BlockStatus itStatus = BlockStatus.STARTED;

    @Enumerated(EnumType.STRING)
    private BlockStatus accessStatus = BlockStatus.STARTED;

    @Column(columnDefinition = "boolean default false")
    private boolean assignedToHr;

    @Column(columnDefinition = "boolean default false")
    private boolean assignedToKaufl;

    @Column(columnDefinition = "boolean default false")
    private boolean assignedToIt;

    // геттеры и сеттеры

    public boolean isHrStatusCompleted() {
        return hrStatus == BlockStatus.COMPLETED;
    }

    public boolean isKaufStatusCompleted() {
        return kaufStatus == BlockStatus.COMPLETED;
    }

    public enum BlockStatus {
        NOT_STARTED,
        STARTED,
        COMPLETED
    }
}


