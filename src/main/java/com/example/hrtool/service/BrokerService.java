package com.example.hrtool.service;

import com.example.hrtool.dto.RegisterRequest;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

public interface BrokerService {

    String sendMessage(RegisterRequest message) throws IOException, TimeoutException;

}
