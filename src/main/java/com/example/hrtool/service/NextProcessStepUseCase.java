package com.example.hrtool.service;

import com.example.hrtool.model.SystemUser;

public interface NextProcessStepUseCase {
    void proceed(Long employeeId, SystemUser.Role role);
}

