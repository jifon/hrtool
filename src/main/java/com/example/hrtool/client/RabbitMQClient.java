package com.example.hrtool.client;

import com.example.hrtool.dto.RegisterRequestWithId;
import com.example.hrtool.repository.OutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RabbitMQClient {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper mapper;

    private final OutboxEventRepository outboxEventRepository;

    @Value("${hrtool.rabbitmq.ExchangeName}")
    private String exchangeName;
    @Value("${hrtool.rabbitmq.RoutingKey.publishNewAccount}")
    private String publishNewAccRoutingKey;

    public void publishNewAccount(RegisterRequestWithId request){
        String message = null;
        try {
            message = mapper.writeValueAsString(request);
            publishNewAccount(message);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public void publishNewAccount(String request){
        rabbitTemplate.convertAndSend(exchangeName, publishNewAccRoutingKey, request);
    }

    @RabbitListener(queues = "#{newAccQ()}")
    public void handleNewMessage(String message, @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String routingKey) {
        System.out.println("receiving new message: " + message);
        try{
            switch(routingKey){
                case "account.create.answer":
                case "account.changePW.answer":
                    outboxEventRepository.deleteById(Long.parseLong(message));
                    break;
                default:
            }

        }catch (Exception e){
            throw new AmqpException("Error processing message", e);
        }
    }
}
