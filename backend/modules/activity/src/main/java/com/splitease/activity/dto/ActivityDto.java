package com.splitease.activity.dto;

import com.splitease.activity.domain.ActivityItem;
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
public class ActivityDto {
    private UUID id;
    private ActivityItem.ActivityType type;
    private UUID userId;
    private String userName;
    private UUID groupId;
    private String groupName;
    private UUID expenseId;
    private UUID settlementId;
    private String description;
    private Long amountMinor;
    private String currency;
    private Instant createdAt;
}
