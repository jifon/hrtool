package com.example.hrtool.dto;

import lombok.Data;

@Data
public class EmployeeBlockStatusDto {
    private Long id;
    private String fullName;
    private boolean personalDataFilled;
    private boolean companyDataFilled;
    private boolean qualificationDataFilled;
    private boolean financeDataFilled;
    private boolean inventoryDataFilled;
    private boolean accessDataFilled;
    private boolean sapNumberFilled;
    private String currentStatus;
    private boolean hrCompleted;
    private boolean klCompleted;
    private boolean itCompleted;

    public void setHrCompleted(boolean b) {
    }
}
