package com.sample.foodbridge.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationRequest {

    private Long userId;

    private String type;

    private String message;

    private LocalDateTime readAt;
}