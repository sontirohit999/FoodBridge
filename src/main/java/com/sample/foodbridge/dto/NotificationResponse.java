package com.sample.foodbridge.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationResponse {

    private Long notificationId;

    private Long userId;

    private String userName;

    private String type;

    private String message;

    private LocalDateTime readAt;

    private LocalDateTime createdAt;
}