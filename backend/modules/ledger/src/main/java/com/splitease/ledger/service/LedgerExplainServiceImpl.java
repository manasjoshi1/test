package com.splitease.ledger.service;

import com.splitease.groups.domain.Group;
import com.splitease.groups.repository.GroupRepository;
import com.splitease.ledger.domain.LedgerEntry;
import com.splitease.ledger.dto.LedgerExplainDto;
import com.splitease.ledger.repository.LedgerEntryRepository;
import com.splitease.users.domain.User;
import com.splitease.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LedgerExplainServiceImpl implements LedgerExplainService {
    
    private final LedgerEntryRepository ledgerEntryRepository;
    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    
    @Override
    @Transactional(readOnly = true)
    public LedgerExplainDto explainBalance(UUID userId, UUID groupId, UUID otherUserId) {
        List<LedgerEntry> entries;
        
        if (groupId != null && otherUserId != null) {
            entries = ledgerEntryRepository.findByGroupIdAndUserPair(groupId, userId, otherUserId);
        } else if (groupId != null) {
            entries = ledgerEntryRepository.findByGroupIdAndUserId(groupId, userId);
        } else if (otherUserId != null) {
            entries = ledgerEntryRepository.findByUserPair(userId, otherUserId);
        } else {
            entries = ledgerEntryRepository.findByUserId(userId);
        }
        
        // Collect user IDs
        Set<UUID> userIds = new HashSet<>();
        userIds.add(userId);
        entries.forEach(e -> {
            userIds.add(e.getFromUserId());
            userIds.add(e.getToUserId());
        });
        if (otherUserId != null) {
            userIds.add(otherUserId);
        }
        
        Map<UUID, String> userNames = userRepository.findByIdIn(new ArrayList<>(userIds)).stream()
                .collect(Collectors.toMap(User::getId, User::getName));
        
        String groupName = null;
        if (groupId != null) {
            groupName = groupRepository.findById(groupId)
                    .map(Group::getName)
                    .orElse(null);
        }
        
        // Calculate net balance
        long netBalance = 0;
        for (LedgerEntry entry : entries) {
            if (entry.getToUserId().equals(userId)) {
                netBalance += entry.getAmountMinor();
            } else if (entry.getFromUserId().equals(userId)) {
                netBalance -= entry.getAmountMinor();
            }
        }
        
        // Map entries to DTOs
        List<LedgerExplainDto.LedgerEntryDto> entryDtos = entries.stream()
                .map(e -> LedgerExplainDto.LedgerEntryDto.builder()
                        .id(e.getId())
                        .fromUserId(e.getFromUserId())
                        .fromUserName(userNames.getOrDefault(e.getFromUserId(), "Unknown"))
                        .toUserId(e.getToUserId())
                        .toUserName(userNames.getOrDefault(e.getToUserId(), "Unknown"))
                        .amountMinor(e.getAmountMinor())
                        .currency(e.getCurrency())
                        .type(e.getType())
                        .referenceId(e.getExpenseId() != null ? e.getExpenseId() : e.getSettlementId())
                        .referenceDescription(e.getDescription())
                        .createdAt(e.getCreatedAt())
                        .build())
                .sorted(Comparator.comparing(LedgerExplainDto.LedgerEntryDto::getCreatedAt).reversed())
                .collect(Collectors.toList());
        
        // Generate human-readable explanation
        String explanation = generateExplanation(netBalance, userNames.getOrDefault(userId, "You"), 
                otherUserId != null ? userNames.getOrDefault(otherUserId, "them") : null);
        
        String currency = entries.isEmpty() ? "USD" : entries.get(0).getCurrency();
        
        return LedgerExplainDto.builder()
                .userId(userId)
                .userName(userNames.getOrDefault(userId, "Unknown"))
                .groupId(groupId)
                .groupName(groupName)
                .netBalanceMinor(netBalance)
                .currency(currency)
                .entries(entryDtos)
                .explanation(explanation)
                .build();
    }
    
    private String generateExplanation(long netBalance, String userName, String otherUserName) {
        if (netBalance == 0) {
            if (otherUserName != null) {
                return String.format("%s and %s are settled up!", userName, otherUserName);
            }
            return String.format("%s is all settled up!", userName);
        }
        
        double amount = Math.abs(netBalance) / 100.0;
        if (netBalance > 0) {
            if (otherUserName != null) {
                return String.format("%s is owed $%.2f by %s", userName, amount, otherUserName);
            }
            return String.format("%s is owed $%.2f overall", userName, amount);
        } else {
            if (otherUserName != null) {
                return String.format("%s owes $%.2f to %s", userName, amount, otherUserName);
            }
            return String.format("%s owes $%.2f overall", userName, amount);
        }
    }
}
