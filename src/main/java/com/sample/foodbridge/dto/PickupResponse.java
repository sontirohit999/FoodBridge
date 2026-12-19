package com.sample.foodbridge.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PickupResponse {

    private Long pickupId;

    private Long reservationId;

    private Long volunteerId;
    private String volunteerName;

    private LocalDateTime scheduledAt;
    private LocalDateTime collectedAt;

    private String status;
    private LocalDateTime createdAt;
}