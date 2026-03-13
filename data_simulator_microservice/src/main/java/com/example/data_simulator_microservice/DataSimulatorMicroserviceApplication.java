package com.example.data_simulator_microservice;

import com.example.data_simulator_microservice.config.SimulatorProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableConfigurationProperties(SimulatorProperties.class)
@SpringBootApplication
public class DataSimulatorMicroserviceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DataSimulatorMicroserviceApplication.class, args);
    }
}
