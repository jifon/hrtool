package com.example.hrtool.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DashboardCountsDto {
    private long totalOpen;   // nicht DONE und nicht aborted
    private long aborted;     // AbortState.IN_PROGRESS (A)
    private long done;        // activeProcessSteps leer = DONE
}