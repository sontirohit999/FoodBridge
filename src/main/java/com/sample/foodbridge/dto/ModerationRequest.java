package com.sample.foodbridge.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ModerationRequest {

    private String issueType;
    private String action;
    private Long userId;
    private Long organizationId;
    private Long listingId;
    private String feedback;
    private String notes;
}
