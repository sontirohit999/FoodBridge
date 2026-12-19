package com.sample.foodbridge.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sample.foodbridge.entity.ModerationCase;

public interface ModerationCaseRepository extends JpaRepository<ModerationCase, Long> {

    @Query("""
            SELECT c FROM ModerationCase c
            LEFT JOIN FETCH c.subjectUser
            LEFT JOIN FETCH c.organization
            LEFT JOIN FETCH c.listing
            ORDER BY c.createdAt DESC
            """)
    List<ModerationCase> findAllWithDetails();

    @Modifying
    @Query("UPDATE ModerationCase c SET c.subjectUser = null WHERE c.subjectUser.userId = :userId")
    void detachUser(@Param("userId") Long userId);
}
