package com.splitease.activity.domain;

import com.splitease.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "activity_items", indexes = {
    @Index(name = "idx_activity_group", columnList = "group_id"),
    @Index(name = "idx_activity_user", columnList = "user_id"),
    @Index(name = "idx_activity_created", columnList = "created_at DESC")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityItem extends BaseEntity {
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityType type;
    
    @Column(name = "user_id", nullable = false)
    private UUID userId; // User who performed the action
    
    @Column(name = "group_id")
    private UUID groupId;
    
    @Column(name = "expense_id")
    private UUID expenseId;
    
    @Column(name = "settlement_id")
    private UUID settlementId;
    
    @Column(nullable = false, length = 500)
    private String description;
    
    @Column(name = "amount_minor")
    private Long amountMinor;
    
    @Column(length = 3)
    private String currency;
    
    public enum ActivityType {
        EXPENSE_CREATED,
        EXPENSE_UPDATED,
        EXPENSE_DELETED,
        SETTLEMENT_CREATED,
        GROUP_CREATED,
        MEMBER_ADDED,
        MEMBER_REMOVED
    }
}
