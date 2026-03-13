package com.example.authorization_microservice.mappers;

import com.example.authorization_microservice.dtos.CredentialDTO;
import com.example.authorization_microservice.dtos.RegisterRequestDTO;
import com.example.authorization_microservice.entities.Credential;
import com.example.authorization_microservice.entities.enums.Role;

public class CredentialMapper {

    public static CredentialDTO toDTO(Credential credential) {
        return new CredentialDTO(
                credential.getId(),
                credential.getUsername(),
                credential.getRole().name()
        );
    }

    public static Credential fromRegisterDTO(RegisterRequestDTO dto) {
        return new Credential(
                dto.getUsername(),
                dto.getPassword(),
                Role.valueOf(dto.getRole().toUpperCase())
        );
    }
}
