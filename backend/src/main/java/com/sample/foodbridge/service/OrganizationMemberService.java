package com.sample.foodbridge.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.sample.foodbridge.dto.OrganizationMemberRequest;
import com.sample.foodbridge.dto.OrganizationMemberResponse;
import com.sample.foodbridge.entity.OrganizationMember;
import com.sample.foodbridge.entity.OrganizationMemberId;
import com.sample.foodbridge.entity.Organization;
import com.sample.foodbridge.entity.User;
import com.sample.foodbridge.repository.OrganizationMemberRepository;
import com.sample.foodbridge.repository.OrganizationRepository;
import com.sample.foodbridge.repository.UserRepository;

@Service
public class OrganizationMemberService {

    private final OrganizationMemberRepository memberRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;

    public OrganizationMemberService(
            OrganizationMemberRepository memberRepository,
            OrganizationRepository organizationRepository,
            UserRepository userRepository) {

        this.memberRepository = memberRepository;
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
    }

    // Create Composite ID
    private OrganizationMemberId createId(Long organizationId, Long userId) {

        OrganizationMemberId id = new OrganizationMemberId();

        id.setOrganizationId(organizationId);
        id.setUserId(userId);

        return id;
    }

    // Convert Entity to Response DTO
    private OrganizationMemberResponse convertToResponse(
            OrganizationMember member) {

        OrganizationMemberResponse response =
                new OrganizationMemberResponse();

        response.setOrganizationId(member.getOrganizationId());
        response.setOrganizationName(member.getOrganization().getName());

        response.setUserId(member.getUserId());
        response.setUserName(member.getUser().getName());

        response.setMemberRole(member.getMemberRole());
        response.setJoinedAt(member.getJoinedAt());

        return response;
    }

    // CREATE
    public OrganizationMemberResponse saveMember(
            OrganizationMemberRequest request) {

        OrganizationMemberId id = createId(
                request.getOrganizationId(),
                request.getUserId());

        if (memberRepository.existsById(id)) {
            throw new RuntimeException(
                    "User is already a member of this organization");
        }

        Organization organization =
                organizationRepository.findById(request.getOrganizationId())
                        .orElseThrow(() ->
                                new RuntimeException("Organization not found"));

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        OrganizationMember member = new OrganizationMember();

        member.setOrganizationId(organization.getOrganizationId());
        member.setUserId(user.getUserId());
        member.setOrganization(organization);
        member.setUser(user);
        member.setMemberRole(request.getMemberRole());

        memberRepository.save(member);

        OrganizationMember savedMember =
                memberRepository.findByIdsWithDetails(
                        request.getOrganizationId(),
                        request.getUserId())
                        .orElseThrow(() ->
                                new RuntimeException("Member not found"));

        return convertToResponse(savedMember);
    }

    // READ ALL
    public List<OrganizationMemberResponse> getAllMembers() {

        return memberRepository.findAllWithDetails()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // READ BY COMPOSITE ID
    public OrganizationMemberResponse getMemberByIds(
            Long organizationId, Long userId) {

        OrganizationMember member =
                memberRepository.findByIdsWithDetails(
                        organizationId, userId)
                        .orElseThrow(() ->
                                new RuntimeException("Member not found"));

        return convertToResponse(member);
    }

    // UPDATE
    public OrganizationMemberResponse updateMember(
            Long organizationId,
            Long userId,
            OrganizationMemberRequest request) {

        OrganizationMember member =
                memberRepository.findByIdsWithDetails(
                        organizationId, userId)
                        .orElseThrow(() ->
                                new RuntimeException("Member not found"));

        if (request.getMemberRole() != null) {
            member.setMemberRole(request.getMemberRole());
        }

        memberRepository.save(member);

        OrganizationMember updatedMember =
                memberRepository.findByIdsWithDetails(
                        organizationId, userId)
                        .orElseThrow(() ->
                                new RuntimeException("Member not found"));

        return convertToResponse(updatedMember);
    }

    // DELETE
    public String deleteMember(Long organizationId, Long userId) {

        OrganizationMemberId id = createId(organizationId, userId);

        OrganizationMember member =
                memberRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Member not found"));

        memberRepository.delete(member);

        return "Organization member deleted successfully";
    }
}