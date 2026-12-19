package com.sample.foodbridge.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.sample.foodbridge.dto.NotificationRequest;
import com.sample.foodbridge.dto.NotificationResponse;
import com.sample.foodbridge.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // CREATE
    @PostMapping
    public NotificationResponse saveNotification(
            @RequestBody NotificationRequest request) {

        return notificationService.saveNotification(request);
    }

    // GET ALL
    @GetMapping
    public List<NotificationResponse> getAllNotifications() {

        return notificationService.getAllNotifications();
    }

    // GET BY ID
    @GetMapping("/{id}")
    public NotificationResponse getNotificationById(@PathVariable Long id) {

        return notificationService.getNotificationById(id);
    }

    // GET NOTIFICATIONS BY USER
    @GetMapping("/user/{userId}")
    public List<NotificationResponse> getNotificationsByUser(
            @PathVariable Long userId) {

        return notificationService.getNotificationsByUser(userId);
    }

    // GET UNREAD NOTIFICATIONS
    @GetMapping("/user/{userId}/unread")
    public List<NotificationResponse> getUnreadNotifications(
            @PathVariable Long userId) {

        return notificationService.getUnreadNotifications(userId);
    }

    // GET UNREAD COUNT
    @GetMapping("/user/{userId}/unread/count")
    public long getUnreadCount(@PathVariable Long userId) {

        return notificationService.getUnreadCount(userId);
    }

    // MARK ONE AS READ
    @PutMapping("/{id}/read")
    public NotificationResponse markAsRead(@PathVariable Long id) {

        return notificationService.markAsRead(id);
    }

    // MARK ALL AS READ
    @PutMapping("/user/{userId}/read-all")
    public String markAllAsRead(@PathVariable Long userId) {

        return notificationService.markAllAsRead(userId);
    }

    // UPDATE
    @PutMapping("/{id}")
    public NotificationResponse updateNotification(
            @PathVariable Long id,
            @RequestBody NotificationRequest request) {

        return notificationService.updateNotification(id, request);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public String deleteNotification(@PathVariable Long id) {

        notificationService.deleteNotification(id);

        return "Notification deleted successfully";
    }
}