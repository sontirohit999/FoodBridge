package com.sample.foodbridge.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.sample.foodbridge.dto.OrganizationRequest;
import com.sample.foodbridge.dto.OrganizationResponse;
import com.sample.foodbridge.entity.Organization;
import com.sample.foodbridge.repository.OrganizationRepository;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;

    public OrganizationService(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    // Convert Entity to Response DTO
    private OrganizationResponse convertToResponse(Organization organization) {

        OrganizationResponse response = new OrganizationResponse();

        response.setOrganizationId(organization.getOrganizationId());
        response.setName(organization.getName());
        response.setType(organization.getType());
        response.setVerificationStatus(organization.getVerificationStatus());
        response.setContact(organization.getContact());
        response.setServiceArea(organization.getServiceArea());
        response.setAddress(organization.getAddress());
        response.setCreatedAt(organization.getCreatedAt());

        return response;
    }

    // CREATE
    public OrganizationResponse saveOrganization(OrganizationRequest request) {

        Organization organization = new Organization();

        organization.setName(request.getName());
        organization.setType(request.getType());
        organization.setVerificationStatus(request.getVerificationStatus());
        organization.setContact(request.getContact());
        organization.setServiceArea(request.getServiceArea());
        organization.setAddress(request.getAddress());

        Organization savedOrganization =
                organizationRepository.save(organization);

        return convertToResponse(savedOrganization);
    }

    // READ ALL
    public List<OrganizationResponse> getAllOrganizations() {

        return organizationRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // READ BY ID
    public OrganizationResponse getOrganizationById(Long id) {

        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Organization not found"));

        return convertToResponse(organization);
    }

    // UPDATE
    public OrganizationResponse updateOrganization(
            Long id, OrganizationRequest request) {

        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Organization not found"));

        organization.setName(request.getName());
        organization.setType(request.getType());
        organization.setVerificationStatus(request.getVerificationStatus());
        organization.setContact(request.getContact());
        organization.setServiceArea(request.getServiceArea());
        organization.setAddress(request.getAddress());

        Organization updatedOrganization =
                organizationRepository.save(organization);

        return convertToResponse(updatedOrganization);
    }

    // DELETE
    public String deleteOrganization(Long id) {

        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Organization not found"));

        organizationRepository.delete(organization);

        return "Organization deleted successfully";
    }
}