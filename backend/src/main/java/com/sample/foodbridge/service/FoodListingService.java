package com.sample.foodbridge.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.sample.foodbridge.dto.FoodListingRequest;
import com.sample.foodbridge.dto.FoodListingResponse;

import com.sample.foodbridge.entity.FoodListing;
import com.sample.foodbridge.entity.Organization;
import com.sample.foodbridge.entity.User;

import com.sample.foodbridge.repository.FoodListingRepository;
import com.sample.foodbridge.repository.OrganizationRepository;
import com.sample.foodbridge.repository.UserRepository;
import com.sample.foodbridge.repository.OrganizationMemberRepository;

@Service
public class FoodListingService {

    private final FoodListingRepository foodListingRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final OrganizationMemberRepository organizationMemberRepository;

    public FoodListingService(
            FoodListingRepository foodListingRepository,
            OrganizationRepository organizationRepository,
            UserRepository userRepository,
            OrganizationMemberRepository organizationMemberRepository) {

        this.foodListingRepository = foodListingRepository;
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.organizationMemberRepository = organizationMemberRepository;
    }

    // GET LOGGED-IN USER EMAIL
    private String getLoggedInEmail() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new AccessDeniedException("User is not authenticated");
        }

        return authentication.getName();
    }

    // CHECK WHETHER USER IS ADMIN
    private boolean isAdmin() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    // CHECK DONOR ORGANIZATION OWNERSHIP
    private void checkDonorOwnership(Long organizationId) {

        if (isAdmin()) {
            return;
        }

        String email = getLoggedInEmail();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (!"DONOR".equalsIgnoreCase(user.getRole())) {

            throw new AccessDeniedException(
                    "Only donors can manage food listings");
        }

        boolean isMember = organizationMemberRepository
                .findByOrganizationId(organizationId)
                .stream()
                .anyMatch(member ->
                        Objects.equals(member.getUserId(), user.getUserId())
                        && "DONOR".equalsIgnoreCase(member.getMemberRole()));

        if (!isMember) {

            throw new AccessDeniedException(
                    "You cannot access another organization's food listings");
        }
    }

    // VALIDATION
    private void validateFoodListing(FoodListingRequest request) {

        if (request.getTitle() == null ||
                request.getTitle().isBlank()) {

            throw new IllegalArgumentException(
                    "Food title cannot be empty");
        }

        if (request.getQuantity() == null ||
                request.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Food quantity must be greater than zero");
        }

        LocalDateTime now = LocalDateTime.now();

        if (request.getPreparedAt() == null) {

            throw new IllegalArgumentException(
                    "Prepared date is required");
        }

        if (request.getPreparedAt().isAfter(now)) {

            throw new IllegalArgumentException(
                    "Prepared date cannot be in the future");
        }

        if (request.getExpiryAt() == null) {

            throw new IllegalArgumentException(
                    "Expiry date is required");
        }

        if (!request.getExpiryAt().isAfter(now)) {

            throw new IllegalArgumentException(
                    "Food has already expired or expiry date is invalid");
        }

        if (!request.getExpiryAt().isAfter(request.getPreparedAt())) {

            throw new IllegalArgumentException(
                    "Expiry date must be after prepared date");
        }

        if (request.getStatus() != null &&
                !Arrays.asList("DRAFT", "AVAILABLE")
                        .contains(request.getStatus())) {

            throw new IllegalArgumentException(
                    "New food listing status must be DRAFT or AVAILABLE");
        }
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private FoodListingResponse convertToResponse(FoodListing listing) {

        FoodListingResponse response = new FoodListingResponse();

        response.setListingId(listing.getListingId());

        response.setDonorOrgId(
                listing.getDonorOrganization().getOrganizationId());

        response.setDonorOrgName(
                listing.getDonorOrganization().getName());

        response.setTitle(listing.getTitle());
        response.setCategory(listing.getCategory());
        response.setQuantity(listing.getQuantity());
        response.setUnit(listing.getUnit());
        response.setPreparedAt(listing.getPreparedAt());
        response.setExpiryAt(listing.getExpiryAt());
        response.setStorageNotes(listing.getStorageNotes());
        response.setAllergens(listing.getAllergens());
        response.setStatus(listing.getStatus());
        response.setLocation(listing.getLocation());
        response.setCreatedAt(listing.getCreatedAt());
        response.setUpdatedAt(listing.getUpdatedAt());

        return response;
    }

    // CREATE FOOD LISTING
    @Transactional
    public FoodListingResponse saveFoodListing(
            FoodListingRequest request) {

        validateFoodListing(request);

        if (request.getDonorOrgId() == null) {

            throw new IllegalArgumentException(
                    "Donor organization ID is required");
        }

        checkDonorOwnership(request.getDonorOrgId());

        Organization organization = organizationRepository
                .findById(request.getDonorOrgId())
                .orElseThrow(() ->
                        new RuntimeException("Organization not found"));

        FoodListing listing = new FoodListing();

        listing.setDonorOrganization(organization);
        listing.setTitle(request.getTitle());
        listing.setCategory(request.getCategory());
        listing.setQuantity(request.getQuantity());
        listing.setUnit(request.getUnit());
        listing.setPreparedAt(request.getPreparedAt());
        listing.setExpiryAt(request.getExpiryAt());
        listing.setStorageNotes(request.getStorageNotes());
        listing.setAllergens(request.getAllergens());
        listing.setLocation(request.getLocation());

        listing.setStatus(
                request.getStatus() == null
                        ? "AVAILABLE"
                        : request.getStatus());

        FoodListing savedListing = foodListingRepository.save(listing);

        return convertToResponse(savedListing);
    }

    // GET ALL FOOD LISTINGS
    @Transactional(readOnly = true)
    public List<FoodListingResponse> getAllFoodListings() {

        return foodListingRepository.findAllWithOrganization()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // GET FOOD LISTING BY ID
    @Transactional(readOnly = true)
    public FoodListingResponse getFoodListingById(Long id) {

        FoodListing listing = foodListingRepository
                .findByIdWithOrganization(id)
                .orElseThrow(() ->
                        new RuntimeException("Food listing not found"));

        return convertToResponse(listing);
    }

    // UPDATE FOOD LISTING
    @Transactional
    public FoodListingResponse updateFoodListing(
            Long id,
            FoodListingRequest request) {

        FoodListing listing = foodListingRepository
                .findByIdWithOrganization(id)
                .orElseThrow(() ->
                        new RuntimeException("Food listing not found"));

        checkDonorOwnership(
                listing.getDonorOrganization().getOrganizationId());

        if (!"AVAILABLE".equals(listing.getStatus())) {

            throw new IllegalArgumentException(
                    "Only AVAILABLE food listings can be updated");
        }

        validateFoodListing(request);

        listing.setTitle(request.getTitle());
        listing.setCategory(request.getCategory());
        listing.setQuantity(request.getQuantity());
        listing.setUnit(request.getUnit());
        listing.setPreparedAt(request.getPreparedAt());
        listing.setExpiryAt(request.getExpiryAt());
        listing.setStorageNotes(request.getStorageNotes());
        listing.setAllergens(request.getAllergens());
        listing.setLocation(request.getLocation());

        // ONLY ADMIN CAN CHANGE DONOR ORGANIZATION
        if (request.getDonorOrgId() != null &&
                !request.getDonorOrgId().equals(
                        listing.getDonorOrganization().getOrganizationId())) {

            if (!isAdmin()) {

                throw new AccessDeniedException(
                        "You cannot change the donor organization");
            }

            Organization organization = organizationRepository
                    .findById(request.getDonorOrgId())
                    .orElseThrow(() ->
                            new RuntimeException("Organization not found"));

            listing.setDonorOrganization(organization);
        }

        FoodListing updatedListing = foodListingRepository.save(listing);

        return convertToResponse(updatedListing);
    }

    // DELETE FOOD LISTING
    @Transactional
    public void deleteFoodListing(Long id) {

        FoodListing listing = foodListingRepository
                .findByIdWithOrganization(id)
                .orElseThrow(() ->
                        new RuntimeException("Food listing not found"));

        checkDonorOwnership(
                listing.getDonorOrganization().getOrganizationId());

        if (!"AVAILABLE".equals(listing.getStatus()) &&
                !"DRAFT".equals(listing.getStatus())) {

            throw new IllegalArgumentException(
                    "Only AVAILABLE or DRAFT listings can be deleted");
        }

        foodListingRepository.delete(listing);
    }
}