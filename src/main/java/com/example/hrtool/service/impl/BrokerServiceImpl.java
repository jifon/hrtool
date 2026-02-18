package com.example.hrtool.service.impl;

import com.example.hrtool.dto.RegisterRequest;

import com.example.hrtool.dto.RegisterRequestWithId;
import com.example.hrtool.service.BrokerService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BrokerServiceImpl implements BrokerService {

    private final String EXCHANGE_NAME = "newAccountExchange";
    private final String ROUTING_KEY = "123";

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper mapper;

    @Override
    public void publishNewAccount(RegisterRequestWithId request){
        String message = null;
        try {
            message = mapper.writeValueAsString(request);

        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        rabbitTemplate.convertAndSend(EXCHANGE_NAME, ROUTING_KEY, message);
    }



    /*@Override
    public void publishNewAccount(RegisterRequest request) {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("rabbitmq");
        factory.setUsername("app");
        factory.setPassword("secret");
        factory.setVirtualHost("/");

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
    }*/
}
