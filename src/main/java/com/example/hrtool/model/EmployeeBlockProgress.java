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
    private BlockStatus personalStatus = BlockStatus.NOT_STARTED;

    @Enumerated(EnumType.STRING)
    private BlockStatus companyStatus = BlockStatus.NOT_STARTED;

    @Enumerated(EnumType.STRING)
    private BlockStatus qualificationStatus = BlockStatus.NOT_STARTED;

    @Enumerated(EnumType.STRING)
    private BlockStatus financeStatus = BlockStatus.NOT_STARTED;

    @Enumerated(EnumType.STRING)
    private BlockStatus inventoryStatus = BlockStatus.NOT_STARTED;

    @Enumerated(EnumType.STRING)
    private BlockStatus accessStatus = BlockStatus.NOT_STARTED;

    @Enumerated(EnumType.STRING)
    private BlockStatus sapStatus = BlockStatus.NOT_STARTED;

    @Enumerated(EnumType.STRING)
    private BlockStatus hrStatus = BlockStatus.NOT_STARTED;

    @Enumerated(EnumType.STRING)
    private BlockStatus kaufStatus = BlockStatus.NOT_STARTED;

    @Enumerated(EnumType.STRING)
    private BlockStatus itStatus = BlockStatus.NOT_STARTED;

    public enum BlockStatus {
        NOT_STARTED,
        STARTED,
        COMPLETED
    }
}


