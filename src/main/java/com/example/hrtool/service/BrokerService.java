package com.example.hrtool.service;

import com.example.hrtool.dto.RegisterRequest;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

public interface BrokerService {

    void publishNewAccount(RegisterRequest message);
    //void publishNewAccount(RegisterRequest registerRequest);
}
