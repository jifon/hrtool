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
                registry.addMapping("/**") // for all endpoints
//                      .allowedOrigins("http://localhost:4200") // Only the Angular Frontend
                        .allowedOrigins(
                                "http://localhost",
                                "http://localhost:8080",
                                "http://127.0.0.1",
                                "http://frontend",
                                "http://HR_Backend",
                                "http://TT_Backend",
                                "http://localhost:4200"
                        )
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // acceptable methods
                        .allowedHeaders("*") // allow all headers
                        .allowCredentials(true); // if you need to work with cookies and authorisation
            }
        };
    }
}

