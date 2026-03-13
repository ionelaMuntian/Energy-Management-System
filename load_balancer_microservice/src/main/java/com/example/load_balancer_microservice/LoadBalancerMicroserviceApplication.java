package com.example.load_balancer_microservice;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableRabbit
@SpringBootApplication
public class LoadBalancerMicroserviceApplication {

	public static void main(String[] args) {
		SpringApplication.run(LoadBalancerMicroserviceApplication.class, args);
	}

}
