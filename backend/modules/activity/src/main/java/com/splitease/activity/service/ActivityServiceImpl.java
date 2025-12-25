package com.splitease.activity.service;

import com.splitease.activity.domain.ActivityItem;
import com.splitease.activity.dto.ActivityDto;
import com.splitease.activity.repository.ActivityRepository;
import com.splitease.common.dto.PagedResponse;
import com.splitease.groups.domain.Group;
import com.splitease.groups.repository.GroupRepository;
import com.splitease.groups.service.GroupService;
import com.splitease.users.domain.User;
import com.splitease.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {
    
    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final GroupService groupService;
    
    @Override
    @Async
    @Transactional
    public void logActivity(ActivityItem.ActivityType type, UUID userId, UUID groupId,
                            UUID expenseId, UUID settlementId, String description,
                            Long amountMinor, String currency) {
        ActivityItem item = ActivityItem.builder()
                .type(type)
                .userId(userId)
                .groupId(groupId)
                .expenseId(expenseId)
                .settlementId(settlementId)
                .description(description)
                .amountMinor(amountMinor)
                .currency(currency)
                .build();
        
        activityRepository.save(item);
        log.debug("Activity logged: {} by user {}", type, userId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ActivityDto> getGroupActivity(UUID groupId, UUID userId, int page, int size) {
        groupService.validateMembership(groupId, userId);
        
        Page<ActivityItem> activityPage = activityRepository.findByGroupIdOrderByCreatedAtDesc(
                groupId, PageRequest.of(page, size));
        
        return buildPagedResponse(activityPage, page);
    }
    
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ActivityDto> getUserActivity(UUID userId, int page, int size) {
        Page<ActivityItem> activityPage = activityRepository.findByUserGroups(
                userId, PageRequest.of(page, size));
        
        return buildPagedResponse(activityPage, page);
    }
    
    private PagedResponse<ActivityDto> buildPagedResponse(Page<ActivityItem> activityPage, int page) {
        // Collect user and group IDs
        Set<UUID> userIds = new HashSet<>();
        Set<UUID> groupIds = new HashSet<>();
        
        activityPage.getContent().forEach(a -> {
            userIds.add(a.getUserId());
            if (a.getGroupId() != null) {
                groupIds.add(a.getGroupId());
            }
        });
        
        Map<UUID, String> userNames = userRepository.findByIdIn(new ArrayList<>(userIds)).stream()
                .collect(Collectors.toMap(User::getId, User::getName));
        
        Map<UUID, String> groupNames = groupRepository.findAllById(groupIds).stream()
                .collect(Collectors.toMap(Group::getId, Group::getName));
        
        List<ActivityDto> dtos = activityPage.getContent().stream()
                .map(a -> ActivityDto.builder()
                        .id(a.getId())
                        .type(a.getType())
                        .userId(a.getUserId())
                        .userName(userNames.getOrDefault(a.getUserId(), "Unknown"))
                        .groupId(a.getGroupId())
                        .groupName(a.getGroupId() != null ? groupNames.get(a.getGroupId()) : null)
                        .expenseId(a.getExpenseId())
                        .settlementId(a.getSettlementId())
                        .description(a.getDescription())
                        .amountMinor(a.getAmountMinor())
                        .currency(a.getCurrency())
                        .createdAt(a.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
        
        return PagedResponse.<ActivityDto>builder()
                .items(dtos)
                .hasMore(activityPage.hasNext())
                .totalCount(activityPage.getTotalElements())
                .nextCursor(activityPage.hasNext() ? String.valueOf(page + 1) : null)
                .build();
    }
}
