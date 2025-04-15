package com.example.hrtool.dto;


import com.example.hrtool.model.enums.CommunicationType;
import lombok.Data;

@Data
public class InventoryDto {
    private Long id;
    private Long employeeId;
    private CommunicationType communication;
    private String hardware;
    private String software;
}
