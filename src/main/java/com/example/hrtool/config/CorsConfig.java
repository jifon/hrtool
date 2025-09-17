package com.example.hrtool.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**") // для всех эндпоинтов
                        .allowedOrigins("http://localhost:4200") // только ваш Angular фронт
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH") // допустимые методы
                        .allowedHeaders("*") // разрешаем все заголовки
                        .allowCredentials(true); // если нужно работать с куки и авторизацией
            }
        };
    }
}

