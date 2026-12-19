package com.sample.foodbridge.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.sample.foodbridge.dto.NotificationRequest;
import com.sample.foodbridge.dto.NotificationResponse;
import com.sample.foodbridge.entity.Notification;
import com.sample.foodbridge.entity.User;
import com.sample.foodbridge.repository.NotificationRepository;
import com.sample.foodbridge.repository.UserRepository;
import com.sample.foodbridge.entity.OrganizationMember;
import com.sample.foodbridge.repository.OrganizationMemberRepository;

@Service
public class NotificationService {

	private final OrganizationMemberRepository organizationMemberRepository;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            OrganizationMemberRepository organizationMemberRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.organizationMemberRepository = organizationMemberRepository;
    }

    // ENTITY TO RESPONSE DTO
    private NotificationResponse convertToResponse(Notification notification) {

        NotificationResponse response = new NotificationResponse();

        response.setNotificationId(notification.getNotificationId());
        response.setUserId(notification.getUser().getUserId());
        response.setUserName(notification.getUser().getName());
        response.setType(notification.getType());
        response.setMessage(notification.getMessage());
        response.setReadAt(notification.getReadAt());
        response.setCreatedAt(notification.getCreatedAt());

        return response;
    }

    // CREATE NOTIFICATION
    public NotificationResponse saveNotification(NotificationRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Notification notification = new Notification();

        notification.setUser(user);
        notification.setType(request.getType());
        notification.setMessage(request.getMessage());

        // New notifications should be unread
        notification.setReadAt(null);

        Notification saved = notificationRepository.save(notification);

        return getNotificationById(saved.getNotificationId());
    }

    // INTERNAL METHOD FOR AUTOMATIC NOTIFICATIONS
    public void createNotification(Long userId, String type, String message) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Notification notification = new Notification();

        notification.setUser(user);
        notification.setType(type);
        notification.setMessage(message);
        notification.setReadAt(null);

        notificationRepository.save(notification);
    }

    // GET ALL NOTIFICATIONS
    public List<NotificationResponse> getAllNotifications() {

        return notificationRepository.findAllWithDetails()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // GET NOTIFICATION BY ID
    public NotificationResponse getNotificationById(Long id) {

        Notification notification = notificationRepository
                .findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        return convertToResponse(notification);
    }

    // GET NOTIFICATIONS BY USER
    public List<NotificationResponse> getNotificationsByUser(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }

        return notificationRepository.findByUserIdWithDetails(userId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // GET UNREAD NOTIFICATIONS
    public List<NotificationResponse> getUnreadNotifications(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }

        return notificationRepository.findUnreadByUserId(userId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // COUNT UNREAD NOTIFICATIONS
    public long getUnreadCount(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }

        return notificationRepository.countByUser_UserIdAndReadAtIsNull(userId);
    }

    // MARK ONE NOTIFICATION AS READ
    public NotificationResponse markAsRead(Long id) {

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        notification.setReadAt(LocalDateTime.now());

        notificationRepository.save(notification);

        return getNotificationById(id);
    }

    // MARK ALL NOTIFICATIONS AS READ
    public String markAllAsRead(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }

        List<Notification> notifications =
                notificationRepository.findUnreadByUserId(userId);

        for (Notification notification : notifications) {
            notification.setReadAt(LocalDateTime.now());
        }

        notificationRepository.saveAll(notifications);

        return "All notifications marked as read";
    }
    
    public void notifyOrganizationMembers(
            Long organizationId,
            String type,
            String message) {

        List<OrganizationMember> members =
                organizationMemberRepository.findByOrganizationId(organizationId);

        for (OrganizationMember member : members) {

            createNotification(
                    member.getUserId(),
                    type,
                    message
            );
        }
    }

    // UPDATE NOTIFICATION
    public NotificationResponse updateNotification(
            Long id, NotificationRequest request) {

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        notification.setUser(user);
        notification.setType(request.getType());
        notification.setMessage(request.getMessage());
        notification.setReadAt(request.getReadAt());

        notificationRepository.save(notification);

        return getNotificationById(id);
    }

    // DELETE NOTIFICATION
    public void deleteNotification(Long id) {

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        notificationRepository.delete(notification);
    }
}