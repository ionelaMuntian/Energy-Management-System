package com.example.monitoring_microservice;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableRabbit
@SpringBootApplication
public class MonitoringMicroserviceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MonitoringMicroserviceApplication.class, args);
    }
}
