package com.splitease.notifications.service;

import com.splitease.common.dto.PagedResponse;
import com.splitease.notifications.domain.Notification;
import com.splitease.notifications.dto.NotificationDto;
import com.splitease.notifications.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    
    private final NotificationRepository notificationRepository;
    
    @Override
    @Async
    @Transactional
    public void createNotification(UUID userId, Notification.NotificationType type,
                                   String title, String message,
                                   UUID groupId, UUID expenseId, UUID settlementId) {
        Notification notification = Notification.builder()
                .userId(userId)
                .type(type)
                .title(title)
                .message(message)
                .groupId(groupId)
                .expenseId(expenseId)
                .settlementId(settlementId)
                .build();
        
        notificationRepository.save(notification);
        log.debug("Notification created for user {}: {}", userId, type);
    }
    
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<NotificationDto> getNotifications(UUID userId, int page, int size) {
        Page<Notification> notificationPage = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size));
        
        List<NotificationDto> dtos = notificationPage.getContent().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        
        return PagedResponse.<NotificationDto>builder()
                .items(dtos)
                .hasMore(notificationPage.hasNext())
                .totalCount(notificationPage.getTotalElements())
                .nextCursor(notificationPage.hasNext() ? String.valueOf(page + 1) : null)
                .build();
    }
    
    @Override
    public long getUnreadCount(UUID userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }
    
    @Override
    @Transactional
    public void markAsRead(UUID userId, List<UUID> notificationIds) {
        notificationRepository.markAsRead(userId, notificationIds);
    }
    
    @Override
    @Transactional
    public void markAllAsRead(UUID userId) {
        notificationRepository.markAllAsRead(userId);
    }
    
    private NotificationDto mapToDto(Notification notification) {
        return NotificationDto.builder()
                .id(notification.getId())
                .type(notification.getType())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .read(notification.isRead())
                .groupId(notification.getGroupId())
                .expenseId(notification.getExpenseId())
                .settlementId(notification.getSettlementId())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
