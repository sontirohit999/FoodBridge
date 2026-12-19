package com.sample.foodbridge.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrganizationRequest {

    private String name;
    private String type;
    private String verificationStatus;
    private String contact;
    private String serviceArea;
    private String address;
}