package com.splitease.settlements.service;

import com.splitease.common.dto.PagedResponse;
import com.splitease.common.exception.ValidationException;
import com.splitease.groups.service.GroupService;
import com.splitease.ledger.service.LedgerService;
import com.splitease.settlements.domain.Settlement;
import com.splitease.settlements.dto.CreateSettlementRequest;
import com.splitease.settlements.dto.SettlementDto;
import com.splitease.settlements.repository.SettlementRepository;
import com.splitease.users.domain.User;
import com.splitease.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettlementServiceImpl implements SettlementService {
    
    private final SettlementRepository settlementRepository;
    private final UserRepository userRepository;
    private final GroupService groupService;
    private final LedgerService ledgerService;
    
    @Override
    @Transactional
    public SettlementDto createSettlement(UUID userId, CreateSettlementRequest request) {
        // Validate recipient exists
        if (!userRepository.existsById(request.getToUserId())) {
            throw new ValidationException("Recipient user not found");
        }
        
        // Can't settle with yourself
        if (userId.equals(request.getToUserId())) {
            throw new ValidationException("Cannot settle with yourself");
        }
        
        // Validate group membership if group settlement
        if (request.getGroupId() != null) {
            groupService.validateMembership(request.getGroupId(), userId);
            groupService.validateMembership(request.getGroupId(), request.getToUserId());
        }
        
        Settlement settlement = Settlement.builder()
                .fromUserId(userId)
                .toUserId(request.getToUserId())
                .amountMinor(request.getAmountMinor())
                .currency(request.getCurrency().toUpperCase())
                .groupId(request.getGroupId())
                .settlementDate(request.getSettlementDate() != null ? request.getSettlementDate() : LocalDate.now())
                .notes(request.getNotes())
                .paymentMethod(request.getPaymentMethod())
                .createdBy(userId)
                .build();
        
        Settlement saved = settlementRepository.save(settlement);
        
        // Create ledger entry for settlement
        ledgerService.createSettlementEntry(
                saved.getId(),
                userId,
                request.getToUserId(),
                request.getAmountMinor(),
                request.getCurrency().toUpperCase(),
                request.getGroupId()
        );
        
        log.info("Settlement created: {} from {} to {}", saved.getId(), userId, request.getToUserId());
        return mapToDto(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<SettlementDto> getSettlements(UUID userId, UUID groupId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<Settlement> settlementPage;
        
        if (groupId != null) {
            groupService.validateMembership(groupId, userId);
            settlementPage = settlementRepository.findByGroupIdOrderBySettlementDateDesc(groupId, pageRequest);
        } else {
            settlementPage = settlementRepository.findByUserId(userId, pageRequest);
        }
        
        List<SettlementDto> dtos = settlementPage.getContent().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        
        return PagedResponse.<SettlementDto>builder()
                .items(dtos)
                .hasMore(settlementPage.hasNext())
                .totalCount(settlementPage.getTotalElements())
                .nextCursor(settlementPage.hasNext() ? String.valueOf(page + 1) : null)
                .build();
    }
    
    private SettlementDto mapToDto(Settlement settlement) {
        List<UUID> userIds = List.of(settlement.getFromUserId(), settlement.getToUserId());
        Map<UUID, String> userNames = userRepository.findByIdIn(userIds).stream()
                .collect(Collectors.toMap(User::getId, User::getName));
        
        return SettlementDto.builder()
                .id(settlement.getId())
                .fromUserId(settlement.getFromUserId())
                .fromUserName(userNames.getOrDefault(settlement.getFromUserId(), "Unknown"))
                .toUserId(settlement.getToUserId())
                .toUserName(userNames.getOrDefault(settlement.getToUserId(), "Unknown"))
                .amountMinor(settlement.getAmountMinor())
                .currency(settlement.getCurrency())
                .groupId(settlement.getGroupId())
                .settlementDate(settlement.getSettlementDate())
                .notes(settlement.getNotes())
                .paymentMethod(settlement.getPaymentMethod())
                .createdBy(settlement.getCreatedBy())
                .createdAt(settlement.getCreatedAt())
                .build();
    }
}
