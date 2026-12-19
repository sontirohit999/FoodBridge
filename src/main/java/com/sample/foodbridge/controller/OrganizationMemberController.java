package com.sample.foodbridge.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.sample.foodbridge.dto.OrganizationMemberRequest;
import com.sample.foodbridge.dto.OrganizationMemberResponse;
import com.sample.foodbridge.service.OrganizationMemberService;

@RestController
@RequestMapping("/api/organization-members")
public class OrganizationMemberController {

    private final OrganizationMemberService memberService;

    public OrganizationMemberController(
            OrganizationMemberService memberService) {
        this.memberService = memberService;
    }

    // CREATE
    @PostMapping
    public OrganizationMemberResponse saveMember(
            @RequestBody OrganizationMemberRequest request) {

        return memberService.saveMember(request);
    }

    // READ ALL
    @GetMapping
    public List<OrganizationMemberResponse> getAllMembers() {

        return memberService.getAllMembers();
    }

    // READ BY COMPOSITE ID
    @GetMapping("/{organizationId}/{userId}")
    public OrganizationMemberResponse getMemberByIds(
            @PathVariable Long organizationId,
            @PathVariable Long userId) {

        return memberService.getMemberByIds(organizationId, userId);
    }

    // UPDATE
    @PutMapping("/{organizationId}/{userId}")
    public OrganizationMemberResponse updateMember(
            @PathVariable Long organizationId,
            @PathVariable Long userId,
            @RequestBody OrganizationMemberRequest request) {

        return memberService.updateMember(
                organizationId, userId, request);
    }

    // DELETE
    @DeleteMapping("/{organizationId}/{userId}")
    public String deleteMember(
            @PathVariable Long organizationId,
            @PathVariable Long userId) {

        return memberService.deleteMember(organizationId, userId);
    }
}