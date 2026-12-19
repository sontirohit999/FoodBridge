package com.sample.foodbridge.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sample.foodbridge.entity.Organization;

public interface OrganizationRepository
        extends JpaRepository<Organization, Long> {

}