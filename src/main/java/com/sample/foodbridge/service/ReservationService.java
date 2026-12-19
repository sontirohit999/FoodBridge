
package com.sample.foodbridge.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.sample.foodbridge.dto.ReservationRequest;
import com.sample.foodbridge.dto.ReservationResponse;

import com.sample.foodbridge.entity.Reservation;
import com.sample.foodbridge.entity.FoodListing;
import com.sample.foodbridge.entity.Organization;
import com.sample.foodbridge.entity.User;

import com.sample.foodbridge.repository.ReservationRepository;
import com.sample.foodbridge.repository.FoodListingRepository;
import com.sample.foodbridge.repository.OrganizationRepository;
import com.sample.foodbridge.repository.UserRepository;
import com.sample.foodbridge.repository.OrganizationMemberRepository;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final FoodListingRepository foodListingRepository;
    private final OrganizationRepository organizationRepository;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final OrganizationMemberRepository organizationMemberRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            FoodListingRepository foodListingRepository,
            OrganizationRepository organizationRepository,
            NotificationService notificationService,
            UserRepository userRepository,
            OrganizationMemberRepository organizationMemberRepository) {

        this.reservationRepository = reservationRepository;
        this.foodListingRepository = foodListingRepository;
        this.organizationRepository = organizationRepository;
        this.notificationService = notificationService;
        this.userRepository = userRepository;
        this.organizationMemberRepository = organizationMemberRepository;
    }

    // GET LOGGED-IN USER
    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new AccessDeniedException("User is not authenticated");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // CHECK ADMIN
    private boolean isAdmin() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    // CHECK ORGANIZATION MEMBERSHIP
    private boolean isOrganizationMember(
            Long organizationId,
            Long userId,
            String memberRole) {

        if (organizationId == null || userId == null) {
            return false;
        }

        return organizationMemberRepository
                .findByOrganizationId(organizationId)
                .stream()
                .anyMatch(member ->
                        Objects.equals(member.getUserId(), userId)
                        && memberRole.equalsIgnoreCase(member.getMemberRole()));
    }

    // CHECK RECIPIENT OWNERSHIP
    private void checkRecipientOwnership(Long organizationId) {

        if (isAdmin()) {
            return;
        }

        if (organizationId == null) {
            throw new IllegalArgumentException(
                    "Recipient organization ID is required");
        }

        User user = getLoggedInUser();

        if (!"RECIPIENT".equalsIgnoreCase(user.getRole())) {
            throw new AccessDeniedException(
                    "Only RECIPIENT users can perform this operation");
        }

        boolean isMember = isOrganizationMember(
                organizationId,
                user.getUserId(),
                "RECIPIENT");

        if (!isMember) {
            throw new AccessDeniedException(
                    "Your account is not a member of this recipient organization");
        }
    }

    // CHECK DONOR OWNERSHIP
    private void checkDonorOwnership(Long organizationId) {

        if (isAdmin()) {
            return;
        }

        if (organizationId == null) {
            throw new IllegalArgumentException(
                    "Donor organization ID is required");
        }

        User user = getLoggedInUser();

        if (!"DONOR".equalsIgnoreCase(user.getRole())) {
            throw new AccessDeniedException(
                    "Only DONOR users can perform this operation");
        }

        boolean isMember = isOrganizationMember(
                organizationId,
                user.getUserId(),
                "DONOR");

        if (!isMember) {
            throw new AccessDeniedException(
                    "Your account is not a member of this donor organization");
        }
    }

    // CHECK RESERVATION ACCESS
    private void checkReservationAccess(Reservation reservation) {

        if (isAdmin()) {
            return;
        }

        User user = getLoggedInUser();

        String role = user.getRole();

        Long userId = user.getUserId();

        Long donorOrgId = reservation.getFoodListing()
                .getDonorOrganization()
                .getOrganizationId();

        Long recipientOrgId = reservation.getRecipientOrganization()
                .getOrganizationId();

        boolean allowed = false;

        if ("DONOR".equalsIgnoreCase(role)) {

            allowed = isOrganizationMember(
                    donorOrgId, userId, "DONOR");

        } else if ("RECIPIENT".equalsIgnoreCase(role)) {

            allowed = isOrganizationMember(
                    recipientOrgId, userId, "RECIPIENT");
        }

        if (!allowed) {
            throw new AccessDeniedException(
                    "You cannot access this reservation");
        }
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private ReservationResponse convertToResponse(
            Reservation reservation) {

        ReservationResponse response = new ReservationResponse();

        response.setReservationId(reservation.getReservationId());

        response.setListingId(
                reservation.getFoodListing().getListingId());

        response.setListingTitle(
                reservation.getFoodListing().getTitle());

        response.setRecipientOrgId(
                reservation.getRecipientOrganization().getOrganizationId());

        response.setRecipientOrgName(
                reservation.getRecipientOrganization().getName());

        response.setRequestedQuantity(
                reservation.getRequestedQuantity());

        response.setPickupSlot(reservation.getPickupSlot());

        response.setStatus(reservation.getStatus());

        response.setCreatedAt(reservation.getCreatedAt());

        response.setUpdatedAt(reservation.getUpdatedAt());

        return response;
    }

    // BUSINESS VALIDATION
    private void validateReservation(
            ReservationRequest request,
            Long currentReservationId) {

        if (request.getRequestedQuantity() == null ||
                request.getRequestedQuantity().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Requested quantity must be greater than zero");
        }

        if (request.getListingId() == null) {
            throw new IllegalArgumentException(
                    "Food listing ID is required");
        }

        FoodListing listing = foodListingRepository
                .findById(request.getListingId())
                .orElseThrow(() ->
                        new RuntimeException("Food listing not found"));

        if (!"AVAILABLE".equals(listing.getStatus())) {
            throw new IllegalArgumentException(
                    "Food listing is not available for reservation");
        }

        if (request.getRecipientOrgId() == null) {
            throw new IllegalArgumentException(
                    "Recipient organization ID is required");
        }

        Organization organization = organizationRepository
                .findById(request.getRecipientOrgId())
                .orElseThrow(() ->
                        new RuntimeException("Organization not found"));

        if (!"APPROVED".equals(organization.getVerificationStatus())) {
            throw new IllegalArgumentException(
                    "Only approved organizations can reserve food");
        }

        BigDecimal reservedQuantity =
                reservationRepository.getReservedQuantity(
                        request.getListingId());

        if (reservedQuantity == null) {
            reservedQuantity = BigDecimal.ZERO;
        }

        if (currentReservationId != null) {

            Reservation currentReservation = reservationRepository
                    .findById(currentReservationId)
                    .orElseThrow(() ->
                            new RuntimeException("Reservation not found"));

            if (request.getListingId().equals(
                    currentReservation.getFoodListing().getListingId())) {

                reservedQuantity = reservedQuantity.subtract(
                        currentReservation.getRequestedQuantity());
            }
        }

        BigDecimal availableQuantity =
                listing.getQuantity().subtract(reservedQuantity);

        if (request.getRequestedQuantity().compareTo(
                availableQuantity) > 0) {

            throw new IllegalArgumentException(
                    "Requested quantity exceeds available food quantity. Available quantity: "
                            + availableQuantity);
        }
    }

    // CREATE RESERVATION
    public ReservationResponse saveReservation(
            ReservationRequest request) {

        if (request.getRecipientOrgId() == null) {
            throw new IllegalArgumentException(
                    "Recipient organization ID is required");
        }

        checkRecipientOwnership(request.getRecipientOrgId());

        validateReservation(request, null);

        FoodListing listing = foodListingRepository
                .findById(request.getListingId())
                .orElseThrow(() ->
                        new RuntimeException("Food listing not found"));

        if (listing.getDonorOrganization().getOrganizationId()
                .equals(request.getRecipientOrgId())) {

            throw new IllegalArgumentException(
                    "An organization cannot reserve its own food listing");
        }

        Organization organization = organizationRepository
                .findById(request.getRecipientOrgId())
                .orElseThrow(() ->
                        new RuntimeException("Organization not found"));

        Reservation reservation = new Reservation();

        reservation.setFoodListing(listing);
        reservation.setRecipientOrganization(organization);
        reservation.setRequestedQuantity(request.getRequestedQuantity());
        reservation.setPickupSlot(request.getPickupSlot());
        reservation.setStatus("PENDING");

        Reservation savedReservation =
                reservationRepository.save(reservation);

        Reservation result = reservationRepository
                .findByIdWithDetails(savedReservation.getReservationId())
                .orElseThrow(() ->
                        new RuntimeException("Reservation not found"));

        // NOTIFY DONOR ORGANIZATION MEMBERS
        Long donorOrgId = result.getFoodListing()
                .getDonorOrganization()
                .getOrganizationId();

        notificationService.notifyOrganizationMembers(
                donorOrgId,
                "NEW_RESERVATION",
                "A new reservation has been received for food listing: "
                        + result.getFoodListing().getTitle()
        );

        return convertToResponse(result);
    }

    // GET ALL RESERVATIONS
    public List<ReservationResponse> getAllReservations() {

        if (isAdmin()) {
            return reservationRepository.findAllWithDetails()
                    .stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
        }

        User user = getLoggedInUser();

        String role = user.getRole();

        if (!"DONOR".equalsIgnoreCase(role) &&
                !"RECIPIENT".equalsIgnoreCase(role)) {

            throw new AccessDeniedException(
                    "You cannot view reservations");
        }

        return reservationRepository.findAllWithDetails()
                .stream()
                .filter(reservation -> {

                    Long donorOrgId = reservation.getFoodListing()
                            .getDonorOrganization()
                            .getOrganizationId();

                    Long recipientOrgId = reservation
                            .getRecipientOrganization()
                            .getOrganizationId();

                    if ("DONOR".equalsIgnoreCase(role)) {
                        return isOrganizationMember(
                                donorOrgId, user.getUserId(), "DONOR");
                    }

                    return isOrganizationMember(
                            recipientOrgId, user.getUserId(), "RECIPIENT");
                })
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // GET RESERVATION BY ID
    public ReservationResponse getReservationById(Long id) {

        Reservation reservation = reservationRepository
                .findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Reservation not found"));

        checkReservationAccess(reservation);

        return convertToResponse(reservation);
    }

    // UPDATE RESERVATION
    public ReservationResponse updateReservation(
            Long id,
            ReservationRequest request) {

        Reservation reservation = reservationRepository
                .findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Reservation not found"));

        checkRecipientOwnership(
                reservation.getRecipientOrganization().getOrganizationId());

        if (!"PENDING".equals(reservation.getStatus())) {
            throw new IllegalArgumentException(
                    "Only PENDING reservations can be updated");
        }

        checkRecipientOwnership(request.getRecipientOrgId());

        validateReservation(request, id);

        FoodListing listing = foodListingRepository
                .findById(request.getListingId())
                .orElseThrow(() ->
                        new RuntimeException("Food listing not found"));

        if (listing.getDonorOrganization().getOrganizationId()
                .equals(request.getRecipientOrgId())) {

            throw new IllegalArgumentException(
                    "An organization cannot reserve its own food listing");
        }

        Organization organization = organizationRepository
                .findById(request.getRecipientOrgId())
                .orElseThrow(() ->
                        new RuntimeException("Organization not found"));

        reservation.setFoodListing(listing);
        reservation.setRecipientOrganization(organization);
        reservation.setRequestedQuantity(request.getRequestedQuantity());
        reservation.setPickupSlot(request.getPickupSlot());

        Reservation updated = reservationRepository.save(reservation);

        Reservation result = reservationRepository
                .findByIdWithDetails(updated.getReservationId())
                .orElseThrow(() ->
                        new RuntimeException("Reservation not found"));

        return convertToResponse(result);
    }

    // DELETE RESERVATION
    public void deleteReservation(Long id) {

        Reservation reservation = reservationRepository
                .findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Reservation not found"));

        checkRecipientOwnership(
                reservation.getRecipientOrganization().getOrganizationId());

        if (!"PENDING".equals(reservation.getStatus())) {
            throw new IllegalArgumentException(
                    "Only PENDING reservations can be deleted");
        }

        reservationRepository.delete(reservation);
    }

    // APPROVE RESERVATION
    public ReservationResponse approveReservation(Long id) {

        Reservation reservation = reservationRepository
                .findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Reservation not found"));

        checkDonorOwnership(
                reservation.getFoodListing()
                        .getDonorOrganization()
                        .getOrganizationId());

        if (!"PENDING".equals(reservation.getStatus())) {
            throw new IllegalArgumentException(
                    "Only PENDING reservations can be approved");
        }

        reservation.setStatus("CONFIRMED");

        reservationRepository.save(reservation);

        Reservation updated = reservationRepository
                .findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Reservation not found"));

        Long recipientOrgId = updated.getRecipientOrganization()
                .getOrganizationId();

        notificationService.notifyOrganizationMembers(
                recipientOrgId,
                "RESERVATION_APPROVED",
                "Your reservation for "
                        + updated.getFoodListing().getTitle()
                        + " has been approved."
        );

        return convertToResponse(updated);
    }

    // REJECT RESERVATION
    public ReservationResponse rejectReservation(Long id) {

        Reservation reservation = reservationRepository
                .findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Reservation not found"));

        checkDonorOwnership(
                reservation.getFoodListing()
                        .getDonorOrganization()
                        .getOrganizationId());

        if (!"PENDING".equals(reservation.getStatus())) {
            throw new IllegalArgumentException(
                    "Only PENDING reservations can be rejected");
        }

        reservation.setStatus("REJECTED");

        reservationRepository.save(reservation);

        Reservation updated = reservationRepository
                .findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Reservation not found"));

        Long recipientOrgId = updated.getRecipientOrganization()
                .getOrganizationId();

        notificationService.notifyOrganizationMembers(
                recipientOrgId,
                "RESERVATION_REJECTED",
                "Your reservation for "
                        + updated.getFoodListing().getTitle()
                        + " has been rejected."
        );

        return convertToResponse(updated);
    }

    // CANCEL RESERVATION
    public ReservationResponse cancelReservation(Long id) {

        Reservation reservation = reservationRepository
                .findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Reservation not found"));

        checkRecipientOwnership(
                reservation.getRecipientOrganization().getOrganizationId());

        if (!"PENDING".equals(reservation.getStatus())
                && !"CONFIRMED".equals(reservation.getStatus())) {

            throw new IllegalArgumentException(
                    "Only PENDING or CONFIRMED reservations can be cancelled");
        }

        reservation.setStatus("CANCELLED");

        reservationRepository.save(reservation);

        Reservation updated = reservationRepository
                .findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Reservation not found"));

        Long donorOrgId = updated.getFoodListing()
                .getDonorOrganization()
                .getOrganizationId();

        notificationService.notifyOrganizationMembers(
                donorOrgId,
                "RESERVATION_CANCELLED",
                "A reservation for "
                        + updated.getFoodListing().getTitle()
                        + " has been cancelled."
        );

        return convertToResponse(updated);
    }
}
