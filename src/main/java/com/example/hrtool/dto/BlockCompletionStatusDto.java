package com.example.hrtool.dto;

import lombok.Data;

@Data
public class BlockCompletionStatusDto {
    private boolean personal;
    private boolean company;
    private boolean qualification;
    private boolean finance;
    private boolean inventory;
    private boolean access;
}

