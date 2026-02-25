package com.example.hrtool.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

    @Value("${hrtool.cors.cideon-ip}")
    private String cidengIp;


    @Bean
    public WebMvcConfigurer corsConfigurer() {

    System.out.println("cidenIp: " + cidengIp);

    System.out.println("corsConfigurer called");

        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                /*registry.addMapping("/**")
                        .allowedOriginPatterns("*")
                        .allowedMethods("*")
                        .allowedHeaders("*")
                        .allowCredentials(true);*/
                registry.addMapping("/**")
                        .allowedOrigins("https://hrtool.cideng.net")
                        .allowedMethods("*")
                        .allowedHeaders("*")
                        .allowCredentials(true);

                /*registry.addMapping("/**") // for all endpoints
                        //.allowedOrigins("http://localhost:4200")
                        .allowedOrigins(
                                cidengIp,
                                "http://localhost",
                                "http://localhost:4200",
                                "http://localhost:8080",
                                "http://localhost:8090",
                                "http://127.0.0.1",
                                "http://frontend",
                                "http://HR_Backend",
                                "http://TT_Backend",
                                "http://localhost:4200"
                        )
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH") // allowed methods
                        .allowedHeaders("*") // allow all headers
                        .allowCredentials(true); // for cookies, if we will need them */
            }
        };
    }
}

