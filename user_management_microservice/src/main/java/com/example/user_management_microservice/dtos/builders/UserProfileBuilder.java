package com.example.user_management_microservice.dtos.builders;

import com.example.user_management_microservice.dtos.UserProfileDTO;
import com.example.user_management_microservice.dtos.UserProfileDetailsDTO;
import com.example.user_management_microservice.entities.UserProfile;

public class UserProfileBuilder {

    private UserProfileBuilder() {}

    public static UserProfileDTO toUserProfileDTO(UserProfile entity) {
        return new UserProfileDTO(
                entity.getId(),
                entity.getFirstName(),
                entity.getLastName()
        );
    }

    public static UserProfileDetailsDTO toUserProfileDetailsDTO(UserProfile entity) {
        return new UserProfileDetailsDTO(
                entity.getId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getAddress(),
                entity.getEmail(),
                entity.getPhoneNumber()
        );
    }

    public static UserProfile toEntity(UserProfileDetailsDTO dto) {
        UserProfile entity = new UserProfile();
        entity.setId(dto.getId());
        entity.setFirstName(dto.getFirstName());
        entity.setLastName(dto.getLastName());
        entity.setAddress(dto.getAddress());
        entity.setEmail(dto.getEmail());
        entity.setPhoneNumber(dto.getPhoneNumber());
        return entity;
    }
}
