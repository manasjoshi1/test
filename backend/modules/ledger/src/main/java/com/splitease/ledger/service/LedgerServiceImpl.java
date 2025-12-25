package com.splitease.ledger.service;

import com.splitease.common.util.DebtSimplifier;
import com.splitease.ledger.domain.LedgerEntry;
import com.splitease.ledger.domain.PairBalance;
import com.splitease.ledger.dto.BalanceDto;
import com.splitease.ledger.dto.SimplifiedDebtDto;
import com.splitease.ledger.repository.LedgerEntryRepository;
import com.splitease.ledger.repository.PairBalanceRepository;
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
public class LedgerServiceImpl implements LedgerService {
    
    private final LedgerEntryRepository ledgerEntryRepository;
    private final PairBalanceRepository pairBalanceRepository;
    private final UserRepository userRepository;
    
    @Override
    @Transactional
    public void createExpenseEntries(UUID expenseId, UUID groupId,
                                     Map<UUID, Long> paidAmounts,
                                     Map<UUID, Long> owedAmounts,
                                     String currency) {
        // Calculate net per user
        Map<UUID, Long> netAmounts = new HashMap<>();
        
        paidAmounts.forEach((userId, amount) -> 
            netAmounts.merge(userId, amount, Long::sum));
        owedAmounts.forEach((userId, amount) -> 
            netAmounts.merge(userId, -amount, Long::sum));
        
        // Generate minimal transfers using debt simplification
        List<DebtSimplifier.Transfer> transfers = DebtSimplifier.simplifyDebts(netAmounts);
        
        // Create ledger entries for each transfer
        for (DebtSimplifier.Transfer transfer : transfers) {
            LedgerEntry entry = LedgerEntry.builder()
                    .fromUserId(UUID.fromString(transfer.getFromUserId()))
                    .toUserId(UUID.fromString(transfer.getToUserId()))
                    .amountMinor(transfer.getAmountMinor())
                    .currency(currency)
                    .groupId(groupId)
                    .expenseId(expenseId)
                    .type(LedgerEntry.LedgerEntryType.EXPENSE)
                    .build();
            
            ledgerEntryRepository.save(entry);
            
            // Update pair balances
            updatePairBalance(
                    UUID.fromString(transfer.getFromUserId()),
                    UUID.fromString(transfer.getToUserId()),
                    transfer.getAmountMinor(),
                    currency,
                    groupId
            );
            
            // Also update overall balance (groupId = null)
            if (groupId != null) {
                updatePairBalance(
                        UUID.fromString(transfer.getFromUserId()),
                        UUID.fromString(transfer.getToUserId()),
                        transfer.getAmountMinor(),
                        currency,
                        null
                );
            }
        }
        
        log.info("Created {} ledger entries for expense {}", transfers.size(), expenseId);
    }
    
    @Override
    @Transactional
    public void reverseExpenseEntries(UUID expenseId) {
        List<LedgerEntry> entries = ledgerEntryRepository.findByExpenseId(expenseId);
        
        for (LedgerEntry entry : entries) {
            if (entry.getType() == LedgerEntry.LedgerEntryType.EXPENSE) {
                // Create reversal entry
                LedgerEntry reversal = LedgerEntry.builder()
                        .fromUserId(entry.getToUserId())
                        .toUserId(entry.getFromUserId())
                        .amountMinor(entry.getAmountMinor())
                        .currency(entry.getCurrency())
                        .groupId(entry.getGroupId())
                        .expenseId(expenseId)
                        .type(LedgerEntry.LedgerEntryType.EXPENSE_REVERSAL)
                        .description("Reversal of expense entry")
                        .build();
                
                ledgerEntryRepository.save(reversal);
                
                // Update pair balances (reverse direction)
                updatePairBalance(
                        entry.getToUserId(),
                        entry.getFromUserId(),
                        entry.getAmountMinor(),
                        entry.getCurrency(),
                        entry.getGroupId()
                );
                
                if (entry.getGroupId() != null) {
                    updatePairBalance(
                            entry.getToUserId(),
                            entry.getFromUserId(),
                            entry.getAmountMinor(),
                            entry.getCurrency(),
                            null
                    );
                }
            }
        }
        
        log.info("Reversed {} ledger entries for expense {}", entries.size(), expenseId);
    }
    
    @Override
    @Transactional
    public void createSettlementEntry(UUID settlementId, UUID fromUserId, UUID toUserId,
                                      Long amountMinor, String currency, UUID groupId) {
        LedgerEntry entry = LedgerEntry.builder()
                .fromUserId(fromUserId)
                .toUserId(toUserId)
                .amountMinor(amountMinor)
                .currency(currency)
                .groupId(groupId)
                .settlementId(settlementId)
                .type(LedgerEntry.LedgerEntryType.SETTLEMENT)
                .description("Settlement payment")
                .build();
        
        ledgerEntryRepository.save(entry);
        
        // Update pair balances
        updatePairBalance(fromUserId, toUserId, amountMinor, currency, groupId);
        if (groupId != null) {
            updatePairBalance(fromUserId, toUserId, amountMinor, currency, null);
        }
        
        log.info("Created settlement entry: {} pays {} amount {}", fromUserId, toUserId, amountMinor);
    }
    
    @Override
    @Transactional(readOnly = true)
    public BalanceDto getOverallBalance(UUID userId) {
        List<PairBalance> balances = pairBalanceRepository.findOverallBalancesForUser(userId);
        return buildBalanceDto(userId, balances, null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public BalanceDto getGroupBalance(UUID userId, UUID groupId) {
        List<PairBalance> balances = pairBalanceRepository.findGroupBalancesForUser(userId, groupId);
        return buildBalanceDto(userId, balances, groupId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<SimplifiedDebtDto> getSimplifiedDebts(UUID groupId) {
        List<PairBalance> balances = pairBalanceRepository.findAllGroupBalances(groupId);
        
        // Build net amounts per user
        Map<String, Long> netAmounts = new HashMap<>();
        String currency = "USD";
        
        for (PairBalance pb : balances) {
            currency = pb.getCurrency();
            // Positive netAmountMinor means userB owes userA
            netAmounts.merge(pb.getUserAId().toString(), pb.getNetAmountMinor(), Long::sum);
            netAmounts.merge(pb.getUserBId().toString(), -pb.getNetAmountMinor(), Long::sum);
        }
        
        List<DebtSimplifier.Transfer> transfers = DebtSimplifier.simplifyDebts(netAmounts);
        
        // Get user names
        Set<UUID> userIds = transfers.stream()
                .flatMap(t -> List.of(UUID.fromString(t.getFromUserId()), UUID.fromString(t.getToUserId())).stream())
                .collect(Collectors.toSet());
        Map<UUID, String> userNames = userRepository.findByIdIn(new ArrayList<>(userIds)).stream()
                .collect(Collectors.toMap(User::getId, User::getName));
        
        String finalCurrency = currency;
        return transfers.stream()
                .map(t -> SimplifiedDebtDto.builder()
                        .fromUserId(UUID.fromString(t.getFromUserId()))
                        .fromUserName(userNames.getOrDefault(UUID.fromString(t.getFromUserId()), "Unknown"))
                        .toUserId(UUID.fromString(t.getToUserId()))
                        .toUserName(userNames.getOrDefault(UUID.fromString(t.getToUserId()), "Unknown"))
                        .amountMinor(t.getAmountMinor())
                        .currency(finalCurrency)
                        .build())
                .collect(Collectors.toList());
    }
    
    private void updatePairBalance(UUID fromUserId, UUID toUserId, long amount, 
                                   String currency, UUID groupId) {
        // Normalize user order
        UUID userA, userB;
        boolean fromIsA;
        if (fromUserId.compareTo(toUserId) < 0) {
            userA = fromUserId;
            userB = toUserId;
            fromIsA = true;
        } else {
            userA = toUserId;
            userB = fromUserId;
            fromIsA = false;
        }
        
        PairBalance balance = pairBalanceRepository
                .findByUserPairAndGroupAndCurrency(userA, userB, groupId, currency)
                .orElseGet(() -> PairBalance.createNormalized(userA, userB, groupId, currency));
        
        // fromUser pays toUser
        // If fromIsA: A pays B, so B owes A less -> decrease netAmount
        // If !fromIsA: B pays A, so B owes A more -> increase netAmount
        if (fromIsA) {
            balance.setNetAmountMinor(balance.getNetAmountMinor() - amount);
        } else {
            balance.setNetAmountMinor(balance.getNetAmountMinor() + amount);
        }
        
        pairBalanceRepository.save(balance);
    }
    
    private BalanceDto buildBalanceDto(UUID userId, List<PairBalance> balances, UUID groupId) {
        if (balances.isEmpty()) {
            User user = userRepository.findById(userId).orElse(null);
            return BalanceDto.builder()
                    .userId(userId)
                    .userName(user != null ? user.getName() : "Unknown")
                    .totalOwedMinor(0L)
                    .totalOwingMinor(0L)
                    .netBalanceMinor(0L)
                    .currency("USD")
                    .balances(Collections.emptyList())
                    .build();
        }
        
        // Get all user IDs
        Set<UUID> userIds = new HashSet<>();
        userIds.add(userId);
        balances.forEach(pb -> {
            userIds.add(pb.getUserAId());
            userIds.add(pb.getUserBId());
        });
        Map<UUID, String> userNames = userRepository.findByIdIn(new ArrayList<>(userIds)).stream()
                .collect(Collectors.toMap(User::getId, User::getName));
        
        long totalOwed = 0;
        long totalOwing = 0;
        String currency = balances.get(0).getCurrency();
        
        List<BalanceDto.PairBalanceDto> pairDtos = new ArrayList<>();
        
        for (PairBalance pb : balances) {
            UUID otherUserId;
            long amountOwedToMe;
            
            if (pb.getUserAId().equals(userId)) {
                otherUserId = pb.getUserBId();
                amountOwedToMe = pb.getNetAmountMinor(); // Positive means B owes me (A)
            } else {
                otherUserId = pb.getUserAId();
                amountOwedToMe = -pb.getNetAmountMinor(); // Need to flip sign
            }
            
            if (amountOwedToMe > 0) {
                totalOwed += amountOwedToMe;
            } else {
                totalOwing += -amountOwedToMe;
            }
            
            pairDtos.add(BalanceDto.PairBalanceDto.builder()
                    .otherUserId(otherUserId)
                    .otherUserName(userNames.getOrDefault(otherUserId, "Unknown"))
                    .amountMinor(amountOwedToMe)
                    .currency(pb.getCurrency())
                    .groupId(pb.getGroupId())
                    .build());
        }
        
        return BalanceDto.builder()
                .userId(userId)
                .userName(userNames.getOrDefault(userId, "Unknown"))
                .totalOwedMinor(totalOwed)
                .totalOwingMinor(totalOwing)
                .netBalanceMinor(totalOwed - totalOwing)
                .currency(currency)
                .balances(pairDtos)
                .build();
    }
}
