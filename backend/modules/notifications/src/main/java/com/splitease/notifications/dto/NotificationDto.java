package com.splitease.notifications.dto;

import com.splitease.notifications.domain.Notification;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {
    private UUID id;
    private Notification.NotificationType type;
    private String title;
    private String message;
    private boolean read;
    private UUID groupId;
    private UUID expenseId;
    private UUID settlementId;
    private Instant createdAt;
}
