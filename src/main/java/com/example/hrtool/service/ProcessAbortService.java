package com.example.hrtool.service;

public interface ProcessAbortService {
    void startAbort(Long employeeId, String roleUpper, Long userId);
    void confirmAbort(Long employeeId, String roleUpper);
}

