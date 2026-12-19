package com.sample.foodbridge.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrganizationMemberRequest {

    private Long organizationId;
    private Long userId;
    private String memberRole;
}