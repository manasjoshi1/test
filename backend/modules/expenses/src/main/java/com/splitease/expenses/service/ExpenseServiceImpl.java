package com.splitease.expenses.service;

import com.splitease.common.dto.PagedResponse;
import com.splitease.common.exception.ForbiddenException;
import com.splitease.common.exception.ResourceNotFoundException;
import com.splitease.common.exception.ValidationException;
import com.splitease.common.util.SplitCalculator;
import com.splitease.expenses.domain.Expense;
import com.splitease.expenses.domain.ExpenseShare;
import com.splitease.expenses.dto.CreateExpenseRequest;
import com.splitease.expenses.dto.ExpenseDto;
import com.splitease.expenses.repository.ExpenseRepository;
import com.splitease.groups.service.GroupService;
import com.splitease.ledger.service.LedgerService;
import com.splitease.users.domain.User;
import com.splitease.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {
    
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final GroupService groupService;
    private final LedgerService ledgerService;
    
    @Override
    @Transactional
    public ExpenseDto createExpense(UUID userId, CreateExpenseRequest request) {
        // Validate group membership if group expense
        if (request.getGroupId() != null) {
            groupService.validateMembership(request.getGroupId(), userId);
        }
        
        // Validate payers sum equals total
        long payerSum = request.getPayers().stream()
                .mapToLong(CreateExpenseRequest.PayerShare::getAmountMinor)
                .sum();
        if (payerSum != request.getTotalAmountMinor()) {
            throw new ValidationException("Sum of payer amounts must equal total amount");
        }
        
        // Calculate owed amounts based on split type
        Map<UUID, Long> owedAmounts = calculateOwedAmounts(request);
        
        // Validate owed sum equals total
        long owedSum = owedAmounts.values().stream().mapToLong(Long::longValue).sum();
        if (owedSum != request.getTotalAmountMinor()) {
            throw new ValidationException("Sum of owed amounts must equal total amount");
        }
        
        // Create expense
        Expense expense = Expense.builder()
                .description(request.getDescription())
                .totalAmountMinor(request.getTotalAmountMinor())
                .currency(request.getCurrency().toUpperCase())
                .expenseDate(request.getExpenseDate() != null ? request.getExpenseDate() : LocalDate.now())
                .groupId(request.getGroupId())
                .createdBy(userId)
                .splitType(request.getSplitType())
                .category(request.getCategory())
                .notes(request.getNotes())
                .receiptFileId(request.getReceiptFileId())
                .build();
        
        // Create expense shares
        Map<UUID, Long> paidAmounts = request.getPayers().stream()
                .collect(Collectors.toMap(
                        CreateExpenseRequest.PayerShare::getUserId,
                        CreateExpenseRequest.PayerShare::getAmountMinor,
                        Long::sum
                ));
        
        Set<UUID> allUsers = new HashSet<>();
        allUsers.addAll(paidAmounts.keySet());
        allUsers.addAll(owedAmounts.keySet());
        
        for (UUID uid : allUsers) {
            ExpenseShare share = ExpenseShare.builder()
                    .userId(uid)
                    .paidAmountMinor(paidAmounts.getOrDefault(uid, 0L))
                    .owedAmountMinor(owedAmounts.getOrDefault(uid, 0L))
                    .build();
            
            // Add percentage/shares info if applicable
            if (request.getSplitType() == Expense.SplitType.PERCENT) {
                request.getParticipants().stream()
                        .filter(p -> p.getUserId().equals(uid))
                        .findFirst()
                        .ifPresent(p -> share.setPercentage(p.getPercentage()));
            } else if (request.getSplitType() == Expense.SplitType.SHARES) {
                request.getParticipants().stream()
                        .filter(p -> p.getUserId().equals(uid))
                        .findFirst()
                        .ifPresent(p -> share.setShareCount(p.getShareCount()));
            }
            
            expense.addShare(share);
        }
        
        Expense saved = expenseRepository.save(expense);
        
        // Create ledger entries
        ledgerService.createExpenseEntries(
                saved.getId(),
                saved.getGroupId(),
                paidAmounts,
                owedAmounts,
                saved.getCurrency()
        );
        
        log.info("Expense created: {} by user {}", saved.getId(), userId);
        return mapToDto(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ExpenseDto getExpenseById(UUID expenseId, UUID userId) {
        Expense expense = expenseRepository.findByIdWithShares(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", expenseId));
        
        // Verify user has access (is a share participant or group member)
        boolean isParticipant = expense.getShares().stream()
                .anyMatch(s -> s.getUserId().equals(userId));
        boolean isGroupMember = expense.getGroupId() != null && 
                groupService.isMember(expense.getGroupId(), userId);
        
        if (!isParticipant && !isGroupMember) {
            throw new ForbiddenException("You don't have access to this expense");
        }
        
        return mapToDto(expense);
    }
    
    @Override
    @Transactional
    public ExpenseDto updateExpense(UUID expenseId, UUID userId, CreateExpenseRequest request) {
        Expense expense = expenseRepository.findByIdWithShares(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", expenseId));
        
        // Only creator can edit
        if (!expense.getCreatedBy().equals(userId)) {
            throw new ForbiddenException("Only the expense creator can edit");
        }
        
        // Reverse old ledger entries
        ledgerService.reverseExpenseEntries(expenseId);
        
        // Validate payers sum equals total
        long payerSum = request.getPayers().stream()
                .mapToLong(CreateExpenseRequest.PayerShare::getAmountMinor)
                .sum();
        if (payerSum != request.getTotalAmountMinor()) {
            throw new ValidationException("Sum of payer amounts must equal total amount");
        }
        
        // Calculate new owed amounts
        Map<UUID, Long> owedAmounts = calculateOwedAmounts(request);
        
        // Update expense
        expense.setDescription(request.getDescription());
        expense.setTotalAmountMinor(request.getTotalAmountMinor());
        expense.setCurrency(request.getCurrency().toUpperCase());
        expense.setExpenseDate(request.getExpenseDate() != null ? request.getExpenseDate() : expense.getExpenseDate());
        expense.setSplitType(request.getSplitType());
        expense.setCategory(request.getCategory());
        expense.setNotes(request.getNotes());
        expense.setReceiptFileId(request.getReceiptFileId());
        
        // Update shares
        expense.clearShares();
        
        Map<UUID, Long> paidAmounts = request.getPayers().stream()
                .collect(Collectors.toMap(
                        CreateExpenseRequest.PayerShare::getUserId,
                        CreateExpenseRequest.PayerShare::getAmountMinor,
                        Long::sum
                ));
        
        Set<UUID> allUsers = new HashSet<>();
        allUsers.addAll(paidAmounts.keySet());
        allUsers.addAll(owedAmounts.keySet());
        
        for (UUID uid : allUsers) {
            ExpenseShare share = ExpenseShare.builder()
                    .userId(uid)
                    .paidAmountMinor(paidAmounts.getOrDefault(uid, 0L))
                    .owedAmountMinor(owedAmounts.getOrDefault(uid, 0L))
                    .build();
            expense.addShare(share);
        }
        
        Expense saved = expenseRepository.save(expense);
        
        // Create new ledger entries
        ledgerService.createExpenseEntries(
                saved.getId(),
                saved.getGroupId(),
                paidAmounts,
                owedAmounts,
                saved.getCurrency()
        );
        
        log.info("Expense updated: {} by user {}", saved.getId(), userId);
        return mapToDto(saved);
    }
    
    @Override
    @Transactional
    public void deleteExpense(UUID expenseId, UUID userId) {
        Expense expense = expenseRepository.findByIdWithShares(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", expenseId));
        
        // Only creator can delete
        if (!expense.getCreatedBy().equals(userId)) {
            throw new ForbiddenException("Only the expense creator can delete");
        }
        
        // Reverse ledger entries
        ledgerService.reverseExpenseEntries(expenseId);
        
        // Soft delete
        expense.setDeleted(true);
        expenseRepository.save(expense);
        
        log.info("Expense deleted: {} by user {}", expenseId, userId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ExpenseDto> getExpenses(UUID userId, UUID groupId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<Expense> expensePage;
        
        if (groupId != null) {
            groupService.validateMembership(groupId, userId);
            expensePage = expenseRepository.findByGroupId(groupId, pageRequest);
        } else {
            expensePage = expenseRepository.findByUserId(userId, pageRequest);
        }
        
        List<ExpenseDto> dtos = expensePage.getContent().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        
        return PagedResponse.<ExpenseDto>builder()
                .items(dtos)
                .hasMore(expensePage.hasNext())
                .totalCount(expensePage.getTotalElements())
                .nextCursor(expensePage.hasNext() ? String.valueOf(page + 1) : null)
                .build();
    }
    
    private Map<UUID, Long> calculateOwedAmounts(CreateExpenseRequest request) {
        List<String> participantIds = request.getParticipants().stream()
                .map(p -> p.getUserId().toString())
                .collect(Collectors.toList());
        
        Map<UUID, Long> owedAmounts;
        
        switch (request.getSplitType()) {
            case EQUAL:
                Map<String, Long> equalSplit = SplitCalculator.calculateEqualSplit(
                        request.getTotalAmountMinor(), participantIds);
                owedAmounts = equalSplit.entrySet().stream()
                        .collect(Collectors.toMap(
                                e -> UUID.fromString(e.getKey()),
                                Map.Entry::getValue
                        ));
                break;
                
            case UNEQUAL:
                owedAmounts = request.getParticipants().stream()
                        .collect(Collectors.toMap(
                                CreateExpenseRequest.ParticipantShare::getUserId,
                                p -> p.getAmountMinor() != null ? p.getAmountMinor() : 0L
                        ));
                break;
                
            case PERCENT:
                Map<String, Integer> percentages = request.getParticipants().stream()
                        .collect(Collectors.toMap(
                                p -> p.getUserId().toString(),
                                p -> p.getPercentage() != null ? p.getPercentage() : 0
                        ));
                Map<String, Long> percentSplit = SplitCalculator.calculatePercentSplit(
                        request.getTotalAmountMinor(), percentages);
                owedAmounts = percentSplit.entrySet().stream()
                        .collect(Collectors.toMap(
                                e -> UUID.fromString(e.getKey()),
                                Map.Entry::getValue
                        ));
                break;
                
            case SHARES:
                Map<String, Integer> shares = request.getParticipants().stream()
                        .collect(Collectors.toMap(
                                p -> p.getUserId().toString(),
                                p -> p.getShareCount() != null ? p.getShareCount() : 1
                        ));
                Map<String, Long> sharesSplit = SplitCalculator.calculateSharesSplit(
                        request.getTotalAmountMinor(), shares);
                owedAmounts = sharesSplit.entrySet().stream()
                        .collect(Collectors.toMap(
                                e -> UUID.fromString(e.getKey()),
                                Map.Entry::getValue
                        ));
                break;
                
            default:
                throw new ValidationException("Unsupported split type: " + request.getSplitType());
        }
        
        return owedAmounts;
    }
    
    private ExpenseDto mapToDto(Expense expense) {
        List<UUID> userIds = expense.getShares().stream()
                .map(ExpenseShare::getUserId)
                .collect(Collectors.toList());
        userIds.add(expense.getCreatedBy());
        
        Map<UUID, String> userNames = userRepository.findByIdIn(userIds).stream()
                .collect(Collectors.toMap(User::getId, User::getName));
        
        List<ExpenseDto.ShareDto> shareDtos = expense.getShares().stream()
                .map(s -> ExpenseDto.ShareDto.builder()
                        .userId(s.getUserId())
                        .userName(userNames.getOrDefault(s.getUserId(), "Unknown"))
                        .paidAmountMinor(s.getPaidAmountMinor())
                        .owedAmountMinor(s.getOwedAmountMinor())
                        .percentage(s.getPercentage())
                        .shareCount(s.getShareCount())
                        .build())
                .collect(Collectors.toList());
        
        return ExpenseDto.builder()
                .id(expense.getId())
                .description(expense.getDescription())
                .totalAmountMinor(expense.getTotalAmountMinor())
                .currency(expense.getCurrency())
                .expenseDate(expense.getExpenseDate())
                .groupId(expense.getGroupId())
                .createdBy(expense.getCreatedBy())
                .createdByName(userNames.getOrDefault(expense.getCreatedBy(), "Unknown"))
                .splitType(expense.getSplitType())
                .category(expense.getCategory())
                .notes(expense.getNotes())
                .receiptFileId(expense.getReceiptFileId())
                .shares(shareDtos)
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .build();
    }
}
