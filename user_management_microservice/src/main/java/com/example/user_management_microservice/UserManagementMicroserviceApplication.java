package com.example.user_management_microservice;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableRabbit
@SpringBootApplication
public class UserManagementMicroserviceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserManagementMicroserviceApplication.class, args);
    }
}
