package com.splitease.common.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Utility class for calculating expense splits.
 * All calculations use minor units (cents) to avoid floating point issues.
 */
public final class SplitCalculator {

    private SplitCalculator() {}

    /**
     * Calculate equal split among participants.
     * Distributes remainder cents to first participants.
     * 
     * @param totalMinor Total amount in minor units
     * @param participantIds List of participant IDs
     * @return Map of participantId to owedMinor
     */
    public static Map<String, Long> calculateEqualSplit(long totalMinor, List<String> participantIds) {
        if (participantIds.isEmpty()) {
            throw new IllegalArgumentException("At least one participant required");
        }
        
        int count = participantIds.size();
        long baseAmount = totalMinor / count;
        long remainder = totalMinor % count;
        
        return participantIds.stream()
                .collect(Collectors.toMap(
                        id -> id,
                        id -> {
                            int index = participantIds.indexOf(id);
                            return baseAmount + (index < remainder ? 1 : 0);
                        }
                ));
    }

    /**
     * Calculate percentage-based split.
     * Distributes remainder cents to participants with highest percentages.
     * 
     * @param totalMinor Total amount in minor units
     * @param percentages Map of participantId to percentage (should sum to 100)
     * @return Map of participantId to owedMinor
     */
    public static Map<String, Long> calculatePercentSplit(long totalMinor, Map<String, Integer> percentages) {
        int totalPercent = percentages.values().stream().mapToInt(Integer::intValue).sum();
        if (totalPercent != 100) {
            throw new IllegalArgumentException("Percentages must sum to 100, got: " + totalPercent);
        }
        
        // Calculate initial amounts
        List<String> sortedIds = new ArrayList<>(percentages.keySet());
        sortedIds.sort((a, b) -> percentages.get(b) - percentages.get(a)); // descending by percentage
        
        long allocated = 0;
        java.util.LinkedHashMap<String, Long> result = new java.util.LinkedHashMap<>();
        
        for (int i = 0; i < sortedIds.size(); i++) {
            String id = sortedIds.get(i);
            int percent = percentages.get(id);
            
            if (i == sortedIds.size() - 1) {
                // Last participant gets remainder to ensure exact total
                result.put(id, totalMinor - allocated);
            } else {
                long amount = (totalMinor * percent) / 100;
                result.put(id, amount);
                allocated += amount;
            }
        }
        
        return result;
    }

    /**
     * Calculate shares-based split.
     * 
     * @param totalMinor Total amount in minor units
     * @param shares Map of participantId to number of shares
     * @return Map of participantId to owedMinor
     */
    public static Map<String, Long> calculateSharesSplit(long totalMinor, Map<String, Integer> shares) {
        int totalShares = shares.values().stream().mapToInt(Integer::intValue).sum();
        if (totalShares == 0) {
            throw new IllegalArgumentException("Total shares must be greater than 0");
        }
        
        // Calculate initial amounts
        List<String> sortedIds = new ArrayList<>(shares.keySet());
        sortedIds.sort((a, b) -> shares.get(b) - shares.get(a)); // descending by shares
        
        long allocated = 0;
        java.util.LinkedHashMap<String, Long> result = new java.util.LinkedHashMap<>();
        
        for (int i = 0; i < sortedIds.size(); i++) {
            String id = sortedIds.get(i);
            int shareCount = shares.get(id);
            
            if (i == sortedIds.size() - 1) {
                // Last participant gets remainder
                result.put(id, totalMinor - allocated);
            } else {
                long amount = (totalMinor * shareCount) / totalShares;
                result.put(id, amount);
                allocated += amount;
            }
        }
        
        return result;
    }

    /**
     * Validate unequal split amounts sum to total.
     * 
     * @param totalMinor Total amount in minor units
     * @param amounts Map of participantId to amount
     * @return true if valid
     */
    public static boolean validateUnequalSplit(long totalMinor, Map<String, Long> amounts) {
        long sum = amounts.values().stream().mapToLong(Long::longValue).sum();
        return sum == totalMinor;
    }
}
