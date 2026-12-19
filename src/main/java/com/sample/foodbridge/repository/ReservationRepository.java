package com.sample.foodbridge.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sample.foodbridge.entity.Reservation;

public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {

    @Query("SELECT r FROM Reservation r " +
           "JOIN FETCH r.foodListing " +
           "JOIN FETCH r.recipientOrganization")
    List<Reservation> findAllWithDetails();

    @Query("SELECT r FROM Reservation r " +
           "JOIN FETCH r.foodListing " +
           "JOIN FETCH r.recipientOrganization " +
           "WHERE r.reservationId = :id")
    Optional<Reservation> findByIdWithDetails(
            @Param("id") Long id);

    @Query("SELECT COALESCE(SUM(r.requestedQuantity), 0) " +
           "FROM Reservation r " +
           "WHERE r.foodListing.listingId = :listingId " +
           "AND r.status IN ('PENDING', 'CONFIRMED')")
    BigDecimal getReservedQuantity(
            @Param("listingId") Long listingId);

    // GENERAL COUNTS

    long countByStatus(String status);

    // RECIPIENT DASHBOARD

    long countByRecipientOrganization_OrganizationId(
            Long organizationId);

    long countByRecipientOrganization_OrganizationIdAndStatus(
            Long organizationId, String status);

    // DONOR DASHBOARD

    long countByFoodListing_DonorOrganization_OrganizationId(
            Long organizationId);

    long countByFoodListing_DonorOrganization_OrganizationIdAndStatus(
            Long organizationId, String status);
}