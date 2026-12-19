
package com.sample.foodbridge.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.sample.foodbridge.dto.DashboardResponse;
import com.sample.foodbridge.entity.OrganizationMember;
import com.sample.foodbridge.entity.User;
import com.sample.foodbridge.repository.FoodListingRepository;
import com.sample.foodbridge.repository.OrganizationMemberRepository;
import com.sample.foodbridge.repository.OrganizationRepository;
import com.sample.foodbridge.repository.PickupRepository;
import com.sample.foodbridge.repository.ReservationRepository;
import com.sample.foodbridge.repository.UserRepository;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final FoodListingRepository foodListingRepository;
    private final ReservationRepository reservationRepository;
    private final PickupRepository pickupRepository;

    public DashboardService(
            UserRepository userRepository,
            OrganizationRepository organizationRepository,
            OrganizationMemberRepository organizationMemberRepository,
            FoodListingRepository foodListingRepository,
            ReservationRepository reservationRepository,
            PickupRepository pickupRepository) {

        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.organizationMemberRepository = organizationMemberRepository;
        this.foodListingRepository = foodListingRepository;
        this.reservationRepository = reservationRepository;
        this.pickupRepository = pickupRepository;
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new RuntimeException("User is not authenticated");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private void checkRole(String requiredRole) {

        User user = getLoggedInUser();

        if (!requiredRole.equalsIgnoreCase(user.getRole())
                && !"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new RuntimeException("Access denied");
        }
    }

    private List<OrganizationMember> getUserOrganizations(User user) {

        return organizationMemberRepository.findByUserId(user.getUserId());
    }

    // DONOR DASHBOARD

    public DashboardResponse getDonorDashboard() {

        checkRole("DONOR");

        User user = getLoggedInUser();

        DashboardResponse response = new DashboardResponse();

        for (OrganizationMember member : getUserOrganizations(user)) {

            if (!"DONOR".equalsIgnoreCase(member.getMemberRole())) {
                continue;
            }

            Long orgId = member.getOrganizationId();

            response.setTotalDonations(
                    response.getTotalDonations()
                    + foodListingRepository
                    .countByDonorOrganization_OrganizationId(orgId));

            response.setAvailableDonations(
                    response.getAvailableDonations()
                    + foodListingRepository
                    .countByDonorOrganization_OrganizationIdAndStatus(
                            orgId, "AVAILABLE"));

            response.setTotalReservations(
                    response.getTotalReservations()
                    + reservationRepository
                    .countByFoodListing_DonorOrganization_OrganizationId(orgId));

            response.setConfirmedReservations(
                    response.getConfirmedReservations()
                    + reservationRepository
                    .countByFoodListing_DonorOrganization_OrganizationIdAndStatus(
                            orgId, "CONFIRMED"));

            response.setPendingReservations(
                    response.getPendingReservations()
                    + reservationRepository
                    .countByFoodListing_DonorOrganization_OrganizationIdAndStatus(
                            orgId, "PENDING"));

            response.setTotalPickups(
                    response.getTotalPickups()
                    + pickupRepository
                    .countByReservation_FoodListing_DonorOrganization_OrganizationId(
                            orgId));

            response.setCompletedPickups(
                    response.getCompletedPickups()
                    + pickupRepository
                    .countByReservation_FoodListing_DonorOrganization_OrganizationIdAndStatus(
                            orgId, "COLLECTED"));
        }

        return response;
    }

    // RECIPIENT DASHBOARD

    public DashboardResponse getRecipientDashboard() {

        checkRole("RECIPIENT");

        User user = getLoggedInUser();

        DashboardResponse response = new DashboardResponse();

        for (OrganizationMember member : getUserOrganizations(user)) {

            if (!"RECIPIENT".equalsIgnoreCase(member.getMemberRole())) {
                continue;
            }

            Long orgId = member.getOrganizationId();

            response.setTotalReservations(
                    response.getTotalReservations()
                    + reservationRepository
                    .countByRecipientOrganization_OrganizationId(orgId));

            response.setConfirmedReservations(
                    response.getConfirmedReservations()
                    + reservationRepository
                    .countByRecipientOrganization_OrganizationIdAndStatus(
                            orgId, "CONFIRMED"));

            response.setPendingReservations(
                    response.getPendingReservations()
                    + reservationRepository
                    .countByRecipientOrganization_OrganizationIdAndStatus(
                            orgId, "PENDING"));

            response.setTotalPickups(
                    response.getTotalPickups()
                    + pickupRepository
                    .countByReservation_RecipientOrganization_OrganizationId(
                            orgId));

            response.setCompletedPickups(
                    response.getCompletedPickups()
                    + pickupRepository
                    .countByReservation_RecipientOrganization_OrganizationIdAndStatus(
                            orgId, "COLLECTED"));
        }

        return response;
    }

    // VOLUNTEER DASHBOARD

    public DashboardResponse getVolunteerDashboard() {

        checkRole("VOLUNTEER");

        User user = getLoggedInUser();

        DashboardResponse response = new DashboardResponse();

        response.setTotalPickups(
                pickupRepository.countByVolunteer_UserId(user.getUserId()));

        response.setAssignedPickups(
                pickupRepository.countByVolunteer_UserIdAndStatus(
                        user.getUserId(), "ASSIGNED"));

        response.setCompletedPickups(
                pickupRepository.countByVolunteer_UserIdAndStatus(
                        user.getUserId(), "COLLECTED"));

        return response;
    }

    // ADMIN DASHBOARD

    public DashboardResponse getAdminDashboard() {

        checkRole("ADMIN");

        DashboardResponse response = new DashboardResponse();

        response.setTotalUsers(userRepository.count());

        response.setTotalOrganizations(organizationRepository.count());

        response.setTotalDonations(foodListingRepository.count());

        response.setAvailableDonations(
                foodListingRepository.countByStatus("AVAILABLE"));

        response.setTotalReservations(reservationRepository.count());

        response.setConfirmedReservations(
                reservationRepository.countByStatus("CONFIRMED"));

        response.setPendingReservations(
                reservationRepository.countByStatus("PENDING"));

        response.setTotalPickups(pickupRepository.count());

        response.setAssignedPickups(
                pickupRepository.countByStatus("ASSIGNED"));

        response.setCompletedPickups(
                pickupRepository.countByStatus("COLLECTED"));

        return response;
    }
}
