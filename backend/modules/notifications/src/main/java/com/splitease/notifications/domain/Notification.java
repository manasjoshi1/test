package com.splitease.notifications.domain;

import com.splitease.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "notifications", indexes = {
    @Index(name = "idx_notification_user", columnList = "user_id"),
    @Index(name = "idx_notification_read", columnList = "is_read")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification extends BaseEntity {
    
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;
    
    @Column(nullable = false)
    private String title;
    
    @Column(nullable = false, length = 500)
    private String message;
    
    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private boolean read = false;
    
    @Column(name = "group_id")
    private UUID groupId;
    
    @Column(name = "expense_id")
    private UUID expenseId;
    
    @Column(name = "settlement_id")
    private UUID settlementId;
    
    public enum NotificationType {
        EXPENSE_ADDED,
        EXPENSE_UPDATED,
        EXPENSE_DELETED,
        SETTLEMENT_RECEIVED,
        ADDED_TO_GROUP,
        REMOVED_FROM_GROUP,
        PAYMENT_REMINDER
    }
}
