package com.splitease.activity.service;

import com.splitease.activity.domain.ActivityItem;
import com.splitease.activity.dto.ActivityDto;
import com.splitease.common.dto.PagedResponse;

import java.util.UUID;

public interface ActivityService {
    void logActivity(ActivityItem.ActivityType type, UUID userId, UUID groupId, 
                     UUID expenseId, UUID settlementId, String description,
                     Long amountMinor, String currency);
    
    PagedResponse<ActivityDto> getGroupActivity(UUID groupId, UUID userId, int page, int size);
    PagedResponse<ActivityDto> getUserActivity(UUID userId, int page, int size);
}
