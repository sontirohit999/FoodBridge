package com.sample.foodbridge.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sample.foodbridge.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("SELECT n FROM Notification n JOIN FETCH n.user")
    List<Notification> findAllWithDetails();

    @Query("SELECT n FROM Notification n JOIN FETCH n.user WHERE n.notificationId = :id")
    Optional<Notification> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT n FROM Notification n JOIN FETCH n.user WHERE n.user.userId = :userId ORDER BY n.createdAt DESC")
    List<Notification> findByUserIdWithDetails(@Param("userId") Long userId);

    @Query("SELECT n FROM Notification n JOIN FETCH n.user WHERE n.user.userId = :userId AND n.readAt IS NULL ORDER BY n.createdAt DESC")
    List<Notification> findUnreadByUserId(@Param("userId") Long userId);

    long countByUser_UserIdAndReadAtIsNull(Long userId);

    void deleteByUser_UserId(Long userId);
}