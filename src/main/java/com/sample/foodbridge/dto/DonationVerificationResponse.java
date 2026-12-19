package com.sample.foodbridge.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DonationVerificationResponse {

    private Long verificationId;

    private Long pickupId;

    private BigDecimal donorConfirmedQuantity;

    private BigDecimal recipientConfirmedQuantity;

    private String proofUrl;

    private LocalDateTime verifiedAt;

    private String discrepancyNote;

    private LocalDateTime createdAt;
}