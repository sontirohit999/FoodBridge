package com.sample.foodbridge.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;

import com.sample.foodbridge.entity.Pickup;

public interface PickupRepository extends JpaRepository<Pickup, Long> {

    // FETCH ALL PICKUPS WITH DETAILS
    @Query("SELECT p FROM Pickup p " +
           "JOIN FETCH p.reservation r " +
           "JOIN FETCH r.foodListing f " +
           "JOIN FETCH f.donorOrganization " +
           "JOIN FETCH r.recipientOrganization " +
           "LEFT JOIN FETCH p.volunteer")
    List<Pickup> findAllWithDetails();

    // FETCH PICKUP BY ID
    @Query("SELECT p FROM Pickup p " +
           "JOIN FETCH p.reservation r " +
           "JOIN FETCH r.foodListing f " +
           "JOIN FETCH f.donorOrganization " +
           "JOIN FETCH r.recipientOrganization " +
           "LEFT JOIN FETCH p.volunteer " +
           "WHERE p.pickupId = :id")
    Optional<Pickup> findByIdWithDetails(@Param("id") Long id);

    // CHECK EXISTING PICKUP
    boolean existsByReservation_ReservationId(Long reservationId);

    // DASHBOARD COUNTS

    long countByStatus(String status);

    long countByVolunteer_UserId(Long userId);

    long countByVolunteer_UserIdAndStatus(
            Long userId, String status);

    long countByReservation_FoodListing_DonorOrganization_OrganizationId(
            Long organizationId);

    long countByReservation_FoodListing_DonorOrganization_OrganizationIdAndStatus(
            Long organizationId, String status);

    long countByReservation_RecipientOrganization_OrganizationId(
            Long organizationId);

    long countByReservation_RecipientOrganization_OrganizationIdAndStatus(
            Long organizationId, String status);

    // CLEAR VOLUNTEER BEFORE DELETING USER
    @Modifying
    @Query("UPDATE Pickup p SET p.volunteer = null " +
           "WHERE p.volunteer.userId = :userId")
    void clearVolunteer(@Param("userId") Long userId);
}