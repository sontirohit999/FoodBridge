package com.sample.foodbridge.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sample.foodbridge.entity.FoodListing;

public interface FoodListingRepository extends JpaRepository<FoodListing, Long> {

    // COUNT BY STATUS
    long countByStatus(String status);

    // COUNT DONATIONS BY ORGANIZATION
    long countByDonorOrganization_OrganizationId(Long organizationId);

    // COUNT DONATIONS BY ORGANIZATION AND STATUS
    long countByDonorOrganization_OrganizationIdAndStatus(
            Long organizationId, String status);

    // GET ALL FOOD LISTINGS WITH ORGANIZATION DETAILS
    @Query("SELECT f FROM FoodListing f " +
           "JOIN FETCH f.donorOrganization")
    List<FoodListing> findAllWithOrganization();

    // GET FOOD LISTING BY ID WITH ORGANIZATION DETAILS
    @Query("SELECT f FROM FoodListing f " +
           "JOIN FETCH f.donorOrganization " +
           "WHERE f.listingId = :id")
    Optional<FoodListing> findByIdWithOrganization(
            @Param("id") Long id);

}