package com.example.user_management_microservice.services;

import com.example.user_management_microservice.dtos.UserProfileDTO;
import com.example.user_management_microservice.dtos.UserProfileDetailsDTO;
import com.example.user_management_microservice.dtos.builders.UserProfileBuilder;
import com.example.user_management_microservice.entities.UserProfile;
import com.example.user_management_microservice.handlers.exceptions.model.ResourceNotFoundException;
import com.example.user_management_microservice.repositories.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final DeviceServiceClient deviceServiceClient;

    public UserService(UserRepository userRepository,
                       DeviceServiceClient deviceServiceClient) {
        this.userRepository = userRepository;
        this.deviceServiceClient = deviceServiceClient;
    }

    @Transactional(readOnly = true)
    public List<UserProfileDTO> findAllUsers() {
        return userRepository.findAll().stream()
                .map(UserProfileBuilder::toUserProfileDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserProfileDetailsDTO findUserById(UUID id) {
        UserProfile user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(UserProfile.class.getSimpleName() + " with id: " + id));
        return UserProfileBuilder.toUserProfileDetailsDTO(user);
    }

    /**
     * User CREATION now happens through RabbitMQ sync,
     * when Authorization Service publishes `user.created`.
     * This method is only used for admin edits.
     */
    @Transactional
    public UUID insert(UserProfileDetailsDTO dto) {
        UserProfile user = UserProfileBuilder.toEntity(dto);
        user = userRepository.save(user);
        LOGGER.debug("User with id {} inserted in DB", user.getId());
        return user.getId();
    }

    @Transactional
    public void delete(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException(UserProfile.class.getSimpleName() + " with id: " + id);
        }

        boolean unassigned = deviceServiceClient.unassignAllForUser(id);
        if (!unassigned) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not unassign devices; try again"
            );
        }

        userRepository.deleteById(id);
        LOGGER.debug("User {} deleted after device unassignment", id);
    }

    @Transactional
    public void update(UUID id, UserProfileDetailsDTO dto) {
        UserProfile user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(UserProfile.class.getSimpleName() + " with id: " + id));

        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setAddress(dto.getAddress());
        user.setEmail(dto.getEmail());
        user.setPhoneNumber(dto.getPhoneNumber());

        userRepository.save(user);
        LOGGER.debug("User {} updated", id);
    }

    @Transactional(readOnly = true)
    public UserProfileDetailsDTO findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .map(UserProfileBuilder::toUserProfileDetailsDTO)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found for email"));
    }
}
