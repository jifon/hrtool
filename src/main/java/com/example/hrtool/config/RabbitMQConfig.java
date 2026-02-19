package com.example.hrtool.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${hrtool.rabbitmq.QueueName.newAccAnswer}")
    private String newAccQ;

    @Bean
    public String newAccQ() {
        return newAccQ;
    }
}
