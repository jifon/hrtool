package com.example.hrtool.service.impl;

import com.example.hrtool.dto.RegisterRequest;

import com.example.hrtool.service.BrokerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

@Service
public class BrokerServiceImpl implements BrokerService {

    private final String EXCHANGE_NAME = "newAccount";

    @Override
    public String sendMessage(RegisterRequest request) {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");
        try (Connection connection = factory.newConnection();
             Channel channel = connection.createChannel()) {
            channel.exchangeDeclare(EXCHANGE_NAME, "fanout");

            ObjectMapper mapper = new ObjectMapper();

            String message = mapper.writeValueAsString(request);

            channel.basicPublish(EXCHANGE_NAME, "", null, message.getBytes("UTF-8"));
            //System.out.println(" [x] Sent '" + message + "'");
        } catch (Exception e) {
            System.err.println(e.getMessage());
            e.printStackTrace();
        }
        return "test";
    }
}
