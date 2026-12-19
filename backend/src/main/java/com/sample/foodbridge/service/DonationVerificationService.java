package com.sample.foodbridge.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sample.foodbridge.dto.DonationVerificationRequest;
import com.sample.foodbridge.dto.DonationVerificationResponse;

import com.sample.foodbridge.entity.DonationVerification;
import com.sample.foodbridge.entity.Pickup;
import com.sample.foodbridge.entity.Reservation;
import com.sample.foodbridge.entity.User;

import com.sample.foodbridge.repository.DonationVerificationRepository;
import com.sample.foodbridge.repository.PickupRepository;
import com.sample.foodbridge.repository.UserRepository;
import com.sample.foodbridge.repository.OrganizationMemberRepository;

@Service
@Transactional
public class DonationVerificationService {

    private final DonationVerificationRepository verificationRepository;
    private final PickupRepository pickupRepository;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final OrganizationMemberRepository organizationMemberRepository;

    public DonationVerificationService(
            DonationVerificationRepository verificationRepository,
            PickupRepository pickupRepository,
            NotificationService notificationService,
            UserRepository userRepository,
            OrganizationMemberRepository organizationMemberRepository) {

        this.verificationRepository = verificationRepository;
        this.pickupRepository = pickupRepository;
        this.notificationService = notificationService;
        this.userRepository = userRepository;
        this.organizationMemberRepository = organizationMemberRepository;
    }

    // GET LOGGED-IN USER
    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new AccessDeniedException("Please login first");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new AccessDeniedException("User not found"));
    }

    // CHECK ORGANIZATION MEMBERSHIP
    private boolean isOrganizationMember(
            Long organizationId, Long userId, String role) {

        return organizationMemberRepository
                .findByOrganizationId(organizationId)
                .stream()
                .anyMatch(member ->
                        member.getUser().getUserId().equals(userId)
                        && role.equalsIgnoreCase(member.getMemberRole()));
    }

    // CHECK DONOR OR RECIPIENT ACCESS
    private void checkVerificationAccess(Pickup pickup) {

        User user = getLoggedInUser();

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return;
        }

        Reservation reservation = pickup.getReservation();

        Long donorOrgId = reservation.getFoodListing()
                .getDonorOrganization().getOrganizationId();

        Long recipientOrgId = reservation.getRecipientOrganization()
                .getOrganizationId();

        if ("DONOR".equalsIgnoreCase(user.getRole())
                && isOrganizationMember(
                        donorOrgId, user.getUserId(), "DONOR")) {
            return;
        }

        if ("RECIPIENT".equalsIgnoreCase(user.getRole())
                && isOrganizationMember(
                        recipientOrgId, user.getUserId(), "RECIPIENT")) {
            return;
        }

        throw new AccessDeniedException(
                "You do not have permission to access this verification");
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private DonationVerificationResponse convertToResponse(
            DonationVerification verification) {

        DonationVerificationResponse response =
                new DonationVerificationResponse();

        response.setVerificationId(verification.getVerificationId());

        response.setPickupId(
                verification.getPickup().getPickupId());

        response.setDonorConfirmedQuantity(
                verification.getDonorConfirmedQuantity());

        response.setRecipientConfirmedQuantity(
                verification.getRecipientConfirmedQuantity());

        response.setProofUrl(verification.getProofUrl());

        response.setVerifiedAt(verification.getVerifiedAt());

        response.setDiscrepancyNote(
                verification.getDiscrepancyNote());

        response.setCreatedAt(verification.getCreatedAt());

        return response;
    }

    // CREATE VERIFICATION
    public DonationVerificationResponse saveVerification(
            DonationVerificationRequest request) {

        if (request.getPickupId() == null) {
            throw new IllegalArgumentException("Pickup ID is required");
        }

        Pickup pickup = pickupRepository.findByIdWithDetails(
                request.getPickupId())
                .orElseThrow(() ->
                        new RuntimeException("Pickup not found"));

        checkVerificationAccess(pickup);

        if (!"COLLECTED".equalsIgnoreCase(pickup.getStatus())) {
            throw new IllegalArgumentException(
                    "Only COLLECTED pickups can be verified");
        }

        if (verificationRepository.existsByPickup_PickupId(
                request.getPickupId())) {

            throw new IllegalArgumentException(
                    "Verification already exists for this pickup");
        }

        DonationVerification verification =
                new DonationVerification();

        verification.setPickup(pickup);

        verification.setDonorConfirmedQuantity(
                request.getDonorConfirmedQuantity());

        verification.setRecipientConfirmedQuantity(
                request.getRecipientConfirmedQuantity());

        verification.setProofUrl(request.getProofUrl());

        verification.setDiscrepancyNote(
                request.getDiscrepancyNote());

        verification.setVerifiedAt(null);

        DonationVerification saved =
                verificationRepository.save(verification);

        DonationVerification savedVerification =
                verificationRepository.findByIdWithDetails(
                        saved.getVerificationId())
                        .orElseThrow(() ->
                                new RuntimeException("Verification not found"));

        return convertToResponse(savedVerification);
    }

    // GET ALL VERIFICATIONS
    public List<DonationVerificationResponse> getAllVerifications() {

        User user = getLoggedInUser();

        return verificationRepository.findAllWithDetails()
                .stream()
                .filter(verification -> {

                    if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                        return true;
                    }

                    try {
                        checkVerificationAccess(
                                verification.getPickup());

                        return true;

                    } catch (AccessDeniedException ex) {
                        return false;
                    }
                })
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // GET VERIFICATION BY ID
    public DonationVerificationResponse getVerificationById(Long id) {

        DonationVerification verification =
                verificationRepository.findByIdWithDetails(id)
                        .orElseThrow(() ->
                                new RuntimeException("Verification not found"));

        checkVerificationAccess(verification.getPickup());

        return convertToResponse(verification);
    }

    // UPDATE VERIFICATION
    public DonationVerificationResponse updateVerification(
            Long id, DonationVerificationRequest request) {

        DonationVerification verification =
                verificationRepository.findByIdWithDetails(id)
                        .orElseThrow(() ->
                                new RuntimeException("Verification not found"));

        checkVerificationAccess(verification.getPickup());

        if (verification.getVerifiedAt() != null) {
            throw new IllegalArgumentException(
                    "Verified donations cannot be updated");
        }

        if (request.getPickupId() != null
                && !request.getPickupId().equals(
                        verification.getPickup().getPickupId())) {

            throw new IllegalArgumentException(
                    "Pickup ID cannot be changed");
        }

        verification.setDonorConfirmedQuantity(
                request.getDonorConfirmedQuantity());

        verification.setRecipientConfirmedQuantity(
                request.getRecipientConfirmedQuantity());

        verification.setProofUrl(request.getProofUrl());

        verification.setDiscrepancyNote(
                request.getDiscrepancyNote());

        verificationRepository.save(verification);

        DonationVerification updated =
                verificationRepository.findByIdWithDetails(id)
                        .orElseThrow(() ->
                                new RuntimeException("Verification not found"));

        return convertToResponse(updated);
    }

    // VERIFY DONATION
    public DonationVerificationResponse verifyDonation(Long id) {

        DonationVerification verification =
                verificationRepository.findByIdWithDetails(id)
                        .orElseThrow(() ->
                                new RuntimeException("Verification not found"));

        checkVerificationAccess(verification.getPickup());

        if (verification.getVerifiedAt() != null) {
            throw new IllegalArgumentException(
                    "Donation is already verified");
        }

        BigDecimal donorQuantity =
                verification.getDonorConfirmedQuantity();

        BigDecimal recipientQuantity =
                verification.getRecipientConfirmedQuantity();

        if (donorQuantity == null || recipientQuantity == null) {
            throw new IllegalArgumentException(
                    "Both donor and recipient quantities are required");
        }

        if (donorQuantity.compareTo(BigDecimal.ZERO) <= 0
                || recipientQuantity.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Confirmed quantities must be greater than zero");
        }

        if (donorQuantity.compareTo(recipientQuantity) != 0
                && (verification.getDiscrepancyNote() == null
                || verification.getDiscrepancyNote().trim().isEmpty())) {

            throw new IllegalArgumentException(
                    "Discrepancy note is required when quantities differ");
        }

        verification.setVerifiedAt(LocalDateTime.now());

        verificationRepository.save(verification);

        DonationVerification updated =
                verificationRepository.findByIdWithDetails(id)
                        .orElseThrow(() ->
                                new RuntimeException("Verification not found"));

        Pickup pickup = updated.getPickup();

        Reservation reservation = pickup.getReservation();

        Long donorOrgId = reservation.getFoodListing()
                .getDonorOrganization().getOrganizationId();

        Long recipientOrgId = reservation.getRecipientOrganization()
                .getOrganizationId();

        notificationService.notifyOrganizationMembers(
                donorOrgId,
                "DONATION_VERIFIED",
                "Your donated food has been successfully verified.");

        notificationService.notifyOrganizationMembers(
                recipientOrgId,
                "DONATION_VERIFIED",
                "The received food donation has been successfully verified.");

        return convertToResponse(updated);
    }

    // DELETE VERIFICATION
    public String deleteVerification(Long id) {

        DonationVerification verification =
                verificationRepository.findByIdWithDetails(id)
                        .orElseThrow(() ->
                                new RuntimeException("Verification not found"));

        checkVerificationAccess(verification.getPickup());

        if (verification.getVerifiedAt() != null) {
            throw new IllegalArgumentException(
                    "Verified donations cannot be deleted");
        }

        verificationRepository.delete(verification);

        return "Verification deleted successfully";
    }
}