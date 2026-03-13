package com.example.user_management_microservice.controllers;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI authApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Authorization API")
                        .version("v1")
                        .description("Register, login (JWT issuance), and ForwardAuth validate"))
                .components(new Components()
                        // define bearer so you can attach it to specific ops if needed
                        .addSecuritySchemes("bearer-jwt",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
        // No global security here (register/login should stay public).
    }
}