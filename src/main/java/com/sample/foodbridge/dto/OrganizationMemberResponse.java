package com.sample.foodbridge.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrganizationMemberResponse {

    private Long organizationId;
    private String organizationName;

    private Long userId;
    private String userName;

    private String memberRole;
    private LocalDateTime joinedAt;
}