package com.sample.foodbridge.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.sample.foodbridge.entity.OrganizationMember;
import com.sample.foodbridge.entity.OrganizationMemberId;

public interface OrganizationMemberRepository
        extends JpaRepository<OrganizationMember, OrganizationMemberId> {

    @Query("SELECT m FROM OrganizationMember m " +
           "JOIN FETCH m.organization " +
           "JOIN FETCH m.user")
    List<OrganizationMember> findAllWithDetails();

    @Query("SELECT m FROM OrganizationMember m " +
           "JOIN FETCH m.organization " +
           "JOIN FETCH m.user " +
           "WHERE m.organizationId = :organizationId " +
           "AND m.userId = :userId")
    Optional<OrganizationMember> findByIdsWithDetails(
            @Param("organizationId") Long organizationId,
            @Param("userId") Long userId);

    List<OrganizationMember> findByOrganizationId(Long organizationId);

    @Query("SELECT m FROM OrganizationMember m " +
           "JOIN FETCH m.organization " +
           "JOIN FETCH m.user " +
           "WHERE m.userId = :userId")
    List<OrganizationMember> findByUserId(@Param("userId") Long userId);

    @Modifying
    @Transactional
    @Query("DELETE FROM OrganizationMember m WHERE m.userId = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}