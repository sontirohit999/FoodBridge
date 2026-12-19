package com.sample.foodbridge.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sample.foodbridge.dto.UserRequest;
import com.sample.foodbridge.dto.UserResponse;
import com.sample.foodbridge.entity.User;
import com.sample.foodbridge.repository.ModerationCaseRepository;
import com.sample.foodbridge.repository.NotificationRepository;
import com.sample.foodbridge.repository.OrganizationMemberRepository;
import com.sample.foodbridge.repository.PickupRepository;
import com.sample.foodbridge.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final PickupRepository pickupRepository;
    private final ModerationCaseRepository moderationCaseRepository;

    public UserService(
            UserRepository userRepository,
            NotificationRepository notificationRepository,
            OrganizationMemberRepository organizationMemberRepository,
            PickupRepository pickupRepository,
            ModerationCaseRepository moderationCaseRepository) {

        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.organizationMemberRepository = organizationMemberRepository;
        this.pickupRepository = pickupRepository;
        this.moderationCaseRepository = moderationCaseRepository;
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private UserResponse convertToResponse(User user) {

        UserResponse response = new UserResponse();

        response.setUserId(user.getUserId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());

        return response;
    }

    // CREATE USER
    public UserResponse saveUser(UserRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(request.getRole());
        user.setStatus(request.getStatus());

        User savedUser = userRepository.save(user);

        return convertToResponse(savedUser);
    }

    // GET ALL USERS
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // GET ALL VOLUNTEERS
    public List<UserResponse> getVolunteers() {

        return userRepository.findByRole("VOLUNTEER")
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // GET USER BY ID
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return convertToResponse(user);
    }

    // UPDATE USER
    public UserResponse updateUser(Long id, UserRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (request.getEmail() != null
                && !request.getEmail().equals(user.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {

            throw new RuntimeException("Email already exists");
        }

        if (request.getName() != null) {
            user.setName(request.getName());
        }

        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }

        if (request.getPassword() != null
                && !request.getPassword().isBlank()) {

            user.setPassword(request.getPassword());
        }

        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }

        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }

        User updatedUser = userRepository.save(user);

        return convertToResponse(updatedUser);
    }

    // DELETE USER
    @Transactional
    public String deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // Prevent administrator deletion
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {

            throw new IllegalArgumentException(
                    "Administrator accounts cannot be deleted");
        }

        // Delete notifications
        notificationRepository.deleteByUser_UserId(id);

        // Delete organization memberships
        organizationMemberRepository.deleteByUserId(id);

        // Remove volunteer references from pickups
        pickupRepository.clearVolunteer(id);

        // Detach user from moderation records
        moderationCaseRepository.detachUser(id);

        // Delete user
        userRepository.delete(user);

        return "User deleted successfully";
    }
}