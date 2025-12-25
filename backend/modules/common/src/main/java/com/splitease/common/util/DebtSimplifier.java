package com.splitease.common.util;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.*;

/**
 * Utility for simplifying debts to minimal number of transactions.
 * Uses greedy two-pointer algorithm.
 */
public final class DebtSimplifier {

    private DebtSimplifier() {}

    @Data
    @AllArgsConstructor
    public static class Transfer {
        private String fromUserId;
        private String toUserId;
        private long amountMinor;
    }

    /**
     * Simplify debts to minimal transfers.
     * 
     * @param netBalances Map of userId to net balance (positive = owed, negative = owes)
     * @return List of minimal transfers to settle all debts
     */
    public static List<Transfer> simplifyDebts(Map<String, Long> netBalances) {
        List<Transfer> transfers = new ArrayList<>();
        
        // Separate into creditors (positive balance) and debtors (negative balance)
        List<Map.Entry<String, Long>> creditors = new ArrayList<>();
        List<Map.Entry<String, Long>> debtors = new ArrayList<>();
        
        for (Map.Entry<String, Long> entry : netBalances.entrySet()) {
            if (entry.getValue() > 0) {
                creditors.add(new AbstractMap.SimpleEntry<>(entry.getKey(), entry.getValue()));
            } else if (entry.getValue() < 0) {
                debtors.add(new AbstractMap.SimpleEntry<>(entry.getKey(), -entry.getValue())); // Store as positive
            }
        }
        
        // Sort: creditors by amount descending, debtors by amount descending
        creditors.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        debtors.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        
        // Two-pointer greedy matching
        int i = 0, j = 0;
        long[] creditorAmounts = creditors.stream().mapToLong(Map.Entry::getValue).toArray();
        long[] debtorAmounts = debtors.stream().mapToLong(Map.Entry::getValue).toArray();
        
        while (i < creditors.size() && j < debtors.size()) {
            long creditorNeed = creditorAmounts[i];
            long debtorOwes = debtorAmounts[j];
            
            if (creditorNeed == 0) {
                i++;
                continue;
            }
            if (debtorOwes == 0) {
                j++;
                continue;
            }
            
            long transferAmount = Math.min(creditorNeed, debtorOwes);
            
            transfers.add(new Transfer(
                    debtors.get(j).getKey(),
                    creditors.get(i).getKey(),
                    transferAmount
            ));
            
            creditorAmounts[i] -= transferAmount;
            debtorAmounts[j] -= transferAmount;
            
            if (creditorAmounts[i] == 0) i++;
            if (debtorAmounts[j] == 0) j++;
        }
        
        return transfers;
    }

    /**
     * Calculate net balances from pairwise debts.
     * 
     * @param pairwiseDebts List of (fromUser, toUser, amount) where fromUser owes toUser
     * @return Map of userId to net balance
     */
    public static Map<String, Long> calculateNetBalances(List<Transfer> pairwiseDebts) {
        Map<String, Long> netBalances = new HashMap<>();
        
        for (Transfer debt : pairwiseDebts) {
            netBalances.merge(debt.getFromUserId(), -debt.getAmountMinor(), Long::sum);
            netBalances.merge(debt.getToUserId(), debt.getAmountMinor(), Long::sum);
        }
        
        return netBalances;
    }
}
