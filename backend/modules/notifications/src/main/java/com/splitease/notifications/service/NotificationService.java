package com.splitease.notifications.service;

import com.splitease.common.dto.PagedResponse;
import com.splitease.notifications.domain.Notification;
import com.splitease.notifications.dto.NotificationDto;

import java.util.List;
import java.util.UUID;

public interface NotificationService {
    void createNotification(UUID userId, Notification.NotificationType type, 
                           String title, String message,
                           UUID groupId, UUID expenseId, UUID settlementId);
    
    PagedResponse<NotificationDto> getNotifications(UUID userId, int page, int size);
    long getUnreadCount(UUID userId);
    void markAsRead(UUID userId, List<UUID> notificationIds);
    void markAllAsRead(UUID userId);
}
