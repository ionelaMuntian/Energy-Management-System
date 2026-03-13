package com.example.authorization_microservice.bootstrap;

import com.example.authorization_microservice.entities.Credential;
import com.example.authorization_microservice.entities.enums.Role;
import com.example.authorization_microservice.repositories.CredentialRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrapConfig {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapConfig.class);
    @Bean
    ApplicationRunner adminBootstrap(
            CredentialRepository repo,
            PasswordEncoder encoder,
            @Value("${ADMIN_USERNAME:admin}") String adminUsername,
            @Value("${ADMIN_PASSWORD:Admin!234}") String adminPassword
    ) {
        return args -> {
            // idempotent: do nothing if admin already exists
            if (repo.existsByUsername(adminUsername)) {
                log.info("AdminBootstrap: '{}' already exists. Skipping.", adminUsername);
                return;
            }

            Credential admin = new Credential(
                    adminUsername,
                    encoder.encode(adminPassword),   // store BCRYPT hash
                    Role.ADMIN
            );
            repo.save(admin);
            log.warn("AdminBootstrap: created default ADMIN '{}'. Change the password ASAP.", adminUsername);
        };
    }
}
