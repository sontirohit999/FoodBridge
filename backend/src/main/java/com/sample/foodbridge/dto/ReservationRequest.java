package com.sample.foodbridge.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReservationRequest {

    private Long listingId;

    private Long recipientOrgId;

    private BigDecimal requestedQuantity;

    private LocalDateTime pickupSlot;

    private String status;
}