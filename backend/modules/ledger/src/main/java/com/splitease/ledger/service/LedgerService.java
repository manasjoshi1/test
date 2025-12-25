package com.splitease.ledger.service;

import com.splitease.ledger.dto.BalanceDto;
import com.splitease.ledger.dto.SimplifiedDebtDto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface LedgerService {
    
    /**
     * Create ledger entries for an expense.
     * @param expenseId The expense ID
     * @param groupId The group ID (can be null for non-group expenses)
     * @param paidAmounts Map of userId to amount paid (in minor units)
     * @param owedAmounts Map of userId to amount owed (in minor units)
     * @param currency The currency code
     */
    void createExpenseEntries(UUID expenseId, UUID groupId, 
                              Map<UUID, Long> paidAmounts, 
                              Map<UUID, Long> owedAmounts, 
                              String currency);
    
    /**
     * Reverse ledger entries for an expense (for updates/deletes).
     */
    void reverseExpenseEntries(UUID expenseId);
    
    /**
     * Create ledger entry for a settlement.
     */
    void createSettlementEntry(UUID settlementId, UUID fromUserId, UUID toUserId, 
                               Long amountMinor, String currency, UUID groupId);
    
    /**
     * Get overall balance for a user.
     */
    BalanceDto getOverallBalance(UUID userId);
    
    /**
     * Get balance for a user in a specific group.
     */
    BalanceDto getGroupBalance(UUID userId, UUID groupId);
    
    /**
     * Get simplified debts for a group (minimal transactions to settle).
     */
    List<SimplifiedDebtDto> getSimplifiedDebts(UUID groupId);
}
