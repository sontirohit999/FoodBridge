package com.sample.foodbridge.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PickupRequest {

    private Long reservationId;
    private Long volunteerId;
    private LocalDateTime scheduledAt;
    private LocalDateTime collectedAt;
    private String status;
}