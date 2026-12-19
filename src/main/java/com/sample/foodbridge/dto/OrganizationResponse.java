package com.sample.foodbridge.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrganizationResponse {

    private Long organizationId;
    private String name;
    private String type;
    private String verificationStatus;
    private String contact;
    private String serviceArea;
    private String address;
    private LocalDateTime createdAt;
}