package com.example.hrtool.model.enums;

public enum EmployeeStepStatus {
    RECRUITING("Recruiting"),
    HR("HR"),
    IT("IT"),
    KL("KL"),
    BEREICHSLEITER("Bereichsleiter"),
    COMPLETE("Complete");

    private final String label;

    EmployeeStepStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

