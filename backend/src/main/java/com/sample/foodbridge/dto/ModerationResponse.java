package com.sample.foodbridge.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ModerationResponse {

    private Long caseId;
    private String issueType;
    private String action;
    private String resolution;
    private Long userId;
    private String subjectName;
    private String subjectEmail;
    private String subjectRole;
    private Long organizationId;
    private String organizationName;
    private Long listingId;
    private String listingTitle;
    private String feedback;
    private String notes;
    private LocalDateTime createdAt;
}
