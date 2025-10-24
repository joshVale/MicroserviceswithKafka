package com.microservices.notification.service;

import com.microservices.notification.dto.NotificationDto;

import java.util.List;

public interface NotificationService {
    NotificationDto createNotification(NotificationDto notificationDto);
    NotificationDto getNotificationById(Long id);
    List<NotificationDto> getNotificationsByUserId(Long userId);
    List<NotificationDto> getAllNotifications();
    NotificationDto updateNotificationStatus(Long id, String status);
    void deleteNotification(Long id);
}
