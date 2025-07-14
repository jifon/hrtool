package com.example.hrtool.dto;


import com.example.hrtool.model.enums.CommunicationType;
import lombok.Data;

import java.util.List;

@Data
public class InventoryDto {
    private Long id;
    private Long employeeId;
    private CommunicationType communication;
    private List<HardwareDto> hardware; // названия железа
    private List<SoftwareDto> software; // названия софта
}

