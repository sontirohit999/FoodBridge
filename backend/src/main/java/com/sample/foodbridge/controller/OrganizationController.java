package com.sample.foodbridge.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.sample.foodbridge.dto.OrganizationRequest;
import com.sample.foodbridge.dto.OrganizationResponse;
import com.sample.foodbridge.service.OrganizationService;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    // CREATE
    @PostMapping
    public OrganizationResponse saveOrganization(
            @RequestBody OrganizationRequest request) {

        return organizationService.saveOrganization(request);
    }

    // READ ALL
    @GetMapping
    public List<OrganizationResponse> getAllOrganizations() {

        return organizationService.getAllOrganizations();
    }

    // READ BY ID
    @GetMapping("/{id}")
    public OrganizationResponse getOrganizationById(
            @PathVariable Long id) {

        return organizationService.getOrganizationById(id);
    }

    // UPDATE
    @PutMapping("/{id}")
    public OrganizationResponse updateOrganization(
            @PathVariable Long id,
            @RequestBody OrganizationRequest request) {

        return organizationService.updateOrganization(id, request);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public String deleteOrganization(@PathVariable Long id) {

        return organizationService.deleteOrganization(id);
    }
}