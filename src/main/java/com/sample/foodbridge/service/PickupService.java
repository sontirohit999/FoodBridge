package com.sample.foodbridge.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sample.foodbridge.dto.PickupRequest;
import com.sample.foodbridge.dto.PickupResponse;
import com.sample.foodbridge.entity.Pickup;
import com.sample.foodbridge.entity.Reservation;
import com.sample.foodbridge.entity.User;
import com.sample.foodbridge.repository.PickupRepository;
import com.sample.foodbridge.repository.ReservationRepository;
import com.sample.foodbridge.repository.UserRepository;
import com.sample.foodbridge.repository.OrganizationMemberRepository;

@Service
@Transactional
public class PickupService {

    private final PickupRepository pickupRepository;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final OrganizationMemberRepository organizationMemberRepository;

    public PickupService(
            PickupRepository pickupRepository,
            ReservationRepository reservationRepository,
            UserRepository userRepository,
            NotificationService notificationService,
            OrganizationMemberRepository organizationMemberRepository) {

        this.pickupRepository = pickupRepository;
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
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

    // CHECK ADMIN
    private boolean isAdmin() {

        return "ADMIN".equalsIgnoreCase(getLoggedInUser().getRole());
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

    // CHECK DONOR OWNERSHIP
    private void checkDonorOwnership(Long organizationId) {

        User user = getLoggedInUser();

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return;
        }

        if (!"DONOR".equalsIgnoreCase(user.getRole())
                || !isOrganizationMember(
                        organizationId, user.getUserId(), "DONOR")) {

            throw new AccessDeniedException(
                    "You cannot manage this donor organization's pickup");
        }
    }

    // CHECK PICKUP ACCESS
    private void checkPickupAccess(Pickup pickup) {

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

        if ("VOLUNTEER".equalsIgnoreCase(user.getRole())
                && pickup.getVolunteer() != null
                && pickup.getVolunteer().getUserId()
                        .equals(user.getUserId())) {
            return;
        }

        throw new AccessDeniedException(
                "You do not have permission to access this pickup");
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private PickupResponse convertToResponse(Pickup pickup) {

        PickupResponse response = new PickupResponse();

        response.setPickupId(pickup.getPickupId());

        response.setReservationId(
                pickup.getReservation().getReservationId());

        if (pickup.getVolunteer() != null) {

            response.setVolunteerId(
                    pickup.getVolunteer().getUserId());

            response.setVolunteerName(
                    pickup.getVolunteer().getName());
        }

        response.setScheduledAt(pickup.getScheduledAt());
        response.setCollectedAt(pickup.getCollectedAt());
        response.setStatus(pickup.getStatus());
        response.setCreatedAt(pickup.getCreatedAt());

        return response;
    }

    // CREATE PICKUP
    public PickupResponse savePickup(PickupRequest request) {

        if (request.getReservationId() == null) {
            throw new IllegalArgumentException("Reservation ID is required");
        }

        Reservation reservation = reservationRepository
                .findById(request.getReservationId())
                .orElseThrow(() ->
                        new RuntimeException("Reservation not found"));

        Long donorOrgId = reservation.getFoodListing()
                .getDonorOrganization().getOrganizationId();

        checkDonorOwnership(donorOrgId);

        if (!"CONFIRMED".equals(reservation.getStatus())) {
            throw new IllegalArgumentException(
                    "Pickup can only be created for CONFIRMED reservations");
        }

        if (pickupRepository.existsByReservation_ReservationId(
                request.getReservationId())) {

            throw new IllegalArgumentException(
                    "Pickup already exists for this reservation");
        }

        if (request.getScheduledAt() == null
                || !request.getScheduledAt().isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Pickup schedule must be in the future");
        }

        Pickup pickup = new Pickup();

        pickup.setReservation(reservation);

        if (request.getVolunteerId() != null) {

            User volunteer = userRepository
                    .findById(request.getVolunteerId())
                    .orElseThrow(() ->
                            new RuntimeException("Volunteer not found"));

            if (!"VOLUNTEER".equalsIgnoreCase(volunteer.getRole())) {
                throw new IllegalArgumentException(
                        "Assigned user must have VOLUNTEER role");
            }

            pickup.setVolunteer(volunteer);
            pickup.setStatus("ASSIGNED");

        } else {
            pickup.setStatus("SCHEDULED");
        }

        pickup.setScheduledAt(request.getScheduledAt());
        pickup.setCollectedAt(null);

        Pickup savedPickup = pickupRepository.save(pickup);

        if (savedPickup.getVolunteer() != null) {

            notificationService.createNotification(
                    savedPickup.getVolunteer().getUserId(),
                    "PICKUP_ASSIGNED",
                    "A new food pickup has been assigned to you. Reservation ID: "
                            + savedPickup.getReservation().getReservationId()
            );
        }

        return convertToResponse(savedPickup);
    }

    // GET ALL PICKUPS
    public List<PickupResponse> getAllPickups() {

        return pickupRepository.findAllWithDetails()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // GET PICKUP BY ID
    public PickupResponse getPickupById(Long id) {

        Pickup pickup = pickupRepository.findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Pickup not found"));

        checkPickupAccess(pickup);

        return convertToResponse(pickup);
    }

    // UPDATE PICKUP - DONOR OR ADMIN
    public PickupResponse updatePickup(Long id, PickupRequest request) {

        Pickup pickup = pickupRepository.findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Pickup not found"));

        Reservation reservation = pickup.getReservation();

        Long donorOrgId = reservation.getFoodListing()
                .getDonorOrganization().getOrganizationId();

        checkDonorOwnership(donorOrgId);

        if ("COLLECTED".equals(pickup.getStatus())) {
            throw new IllegalArgumentException(
                    "Collected pickups cannot be updated");
        }

        Long previousVolunteerId = pickup.getVolunteer() != null
                ? pickup.getVolunteer().getUserId()
                : null;

        if (request.getScheduledAt() != null) {

            if (!request.getScheduledAt().isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException(
                        "Pickup schedule must be in the future");
            }

            pickup.setScheduledAt(request.getScheduledAt());
        }

        if (request.getVolunteerId() != null) {

            User volunteer = userRepository
                    .findById(request.getVolunteerId())
                    .orElseThrow(() ->
                            new RuntimeException("Volunteer not found"));

            if (!"VOLUNTEER".equalsIgnoreCase(volunteer.getRole())) {
                throw new IllegalArgumentException(
                        "Assigned user must have VOLUNTEER role");
            }

            pickup.setVolunteer(volunteer);
            pickup.setStatus("ASSIGNED");
        }

        pickupRepository.save(pickup);

        Pickup updatedPickup = pickupRepository.findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Updated pickup not found"));

        if (updatedPickup.getVolunteer() != null
                && !updatedPickup.getVolunteer().getUserId()
                        .equals(previousVolunteerId)) {

            notificationService.createNotification(
                    updatedPickup.getVolunteer().getUserId(),
                    "PICKUP_ASSIGNED",
                    "A food pickup has been assigned to you. Pickup ID: "
                            + updatedPickup.getPickupId()
            );
        }

        return convertToResponse(updatedPickup);
    }

    // MARK PICKUP AS COLLECTED
    // ASSIGNED VOLUNTEER OR ADMIN
    public PickupResponse markPickupCollected(Long id) {

        Pickup pickup = pickupRepository.findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Pickup not found"));

        User user = getLoggedInUser();

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {

            if (!"VOLUNTEER".equalsIgnoreCase(user.getRole())
                    || pickup.getVolunteer() == null
                    || !pickup.getVolunteer().getUserId()
                            .equals(user.getUserId())) {

                throw new AccessDeniedException(
                        "Only the assigned volunteer can collect this pickup");
            }
        }

        if (!"SCHEDULED".equals(pickup.getStatus())
                && !"ASSIGNED".equals(pickup.getStatus())) {

            throw new IllegalArgumentException(
                    "Only SCHEDULED or ASSIGNED pickups can be collected");
        }

        pickup.setStatus("COLLECTED");
        pickup.setCollectedAt(LocalDateTime.now());

        pickupRepository.save(pickup);

        Pickup updatedPickup = pickupRepository.findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Updated pickup not found"));

        sendCollectionNotificationsForPickup(updatedPickup);

        return convertToResponse(updatedPickup);
    }

    // SEND COLLECTION NOTIFICATIONS
    private void sendCollectionNotificationsForPickup(Pickup pickup) {

        Reservation reservation = pickup.getReservation();

        Long donorOrgId = reservation.getFoodListing()
                .getDonorOrganization().getOrganizationId();

        Long recipientOrgId = reservation.getRecipientOrganization()
                .getOrganizationId();

        notificationService.notifyOrganizationMembers(
                donorOrgId,
                "FOOD_COLLECTED",
                "Food has been collected for listing: "
                        + reservation.getFoodListing().getTitle()
        );

        notificationService.notifyOrganizationMembers(
                recipientOrgId,
                "FOOD_COLLECTED",
                "Your reserved food has been collected successfully."
        );
    }

    // SEND NOTIFICATIONS FOR AN ALREADY COLLECTED PICKUP
    public void sendCollectionNotifications(Long id) {

        Pickup pickup = pickupRepository.findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Pickup not found"));

        checkPickupAccess(pickup);

        if (!"COLLECTED".equals(pickup.getStatus())) {
            throw new IllegalArgumentException(
                    "Pickup must be COLLECTED");
        }

        sendCollectionNotificationsForPickup(pickup);
    }

    // DELETE PICKUP - DONOR OR ADMIN
    public void deletePickup(Long id) {

        Pickup pickup = pickupRepository.findByIdWithDetails(id)
                .orElseThrow(() ->
                        new RuntimeException("Pickup not found"));

        Long donorOrgId = pickup.getReservation()
                .getFoodListing()
                .getDonorOrganization()
                .getOrganizationId();

        checkDonorOwnership(donorOrgId);

        if ("COLLECTED".equals(pickup.getStatus())) {
            throw new IllegalArgumentException(
                    "Collected pickups cannot be deleted");
        }

        pickupRepository.delete(pickup);
    }
}