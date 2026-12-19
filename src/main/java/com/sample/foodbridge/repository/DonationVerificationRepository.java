package com.sample.foodbridge.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sample.foodbridge.entity.DonationVerification;

public interface DonationVerificationRepository
        extends JpaRepository<DonationVerification, Long> {

    @Query("SELECT v FROM DonationVerification v " +
           "JOIN FETCH v.pickup p " +
           "JOIN FETCH p.reservation r " +
           "JOIN FETCH r.foodListing f " +
           "JOIN FETCH f.donorOrganization " +
           "JOIN FETCH r.recipientOrganization " +
           "LEFT JOIN FETCH p.volunteer")
    List<DonationVerification> findAllWithDetails();

    @Query("SELECT v FROM DonationVerification v " +
           "JOIN FETCH v.pickup p " +
           "JOIN FETCH p.reservation r " +
           "JOIN FETCH r.foodListing f " +
           "JOIN FETCH f.donorOrganization " +
           "JOIN FETCH r.recipientOrganization " +
           "LEFT JOIN FETCH p.volunteer " +
           "WHERE v.verificationId = :id")
    Optional<DonationVerification> findByIdWithDetails(
            @Param("id") Long id);

    boolean existsByPickup_PickupId(Long pickupId);
}