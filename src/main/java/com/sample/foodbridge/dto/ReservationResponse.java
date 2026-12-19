package com.sample.foodbridge.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReservationResponse {

    private Long reservationId;

    private Long listingId;

    private String listingTitle;

    private Long recipientOrgId;

    private String recipientOrgName;

    private BigDecimal requestedQuantity;

    private LocalDateTime pickupSlot;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}