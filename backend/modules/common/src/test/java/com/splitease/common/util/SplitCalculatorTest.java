package com.splitease.common.util;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SplitCalculatorTest {
    
    @Test
    void calculateEqualSplit_exactDivision() {
        Map<String, Long> result = SplitCalculator.calculateEqualSplit(
                9000L, List.of("user1", "user2", "user3"));
        
        assertEquals(3000L, result.get("user1"));
        assertEquals(3000L, result.get("user2"));
        assertEquals(3000L, result.get("user3"));
        
        // Verify sum equals total
        long sum = result.values().stream().mapToLong(Long::longValue).sum();
        assertEquals(9000L, sum);
    }
    
    @Test
    void calculateEqualSplit_withRemainder() {
        Map<String, Long> result = SplitCalculator.calculateEqualSplit(
                10000L, List.of("user1", "user2", "user3"));
        
        // 10000 / 3 = 3333.33..., remainder 1 cent goes to first user
        assertEquals(3334L, result.get("user1"));
        assertEquals(3333L, result.get("user2"));
        assertEquals(3333L, result.get("user3"));
        
        // Verify sum equals total
        long sum = result.values().stream().mapToLong(Long::longValue).sum();
        assertEquals(10000L, sum);
    }
    
    @Test
    void calculateEqualSplit_twoParticipants() {
        Map<String, Long> result = SplitCalculator.calculateEqualSplit(
                5001L, List.of("user1", "user2"));
        
        assertEquals(2501L, result.get("user1"));
        assertEquals(2500L, result.get("user2"));
        
        // Verify sum equals total
        long sum = result.values().stream().mapToLong(Long::longValue).sum();
        assertEquals(5001L, sum);
    }
    
    @Test
    void calculateEqualSplit_singleParticipant() {
        Map<String, Long> result = SplitCalculator.calculateEqualSplit(
                10000L, List.of("user1"));
        
        assertEquals(10000L, result.get("user1"));
    }
    
    @Test
    void calculateEqualSplit_emptyParticipants_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                SplitCalculator.calculateEqualSplit(10000L, List.of()));
    }
    
    @Test
    void calculatePercentSplit_exactPercentages() {
        Map<String, Integer> percentages = Map.of(
                "user1", 50,
                "user2", 30,
                "user3", 20
        );
        
        Map<String, Long> result = SplitCalculator.calculatePercentSplit(10000L, percentages);
        
        // Verify sum equals total
        long sum = result.values().stream().mapToLong(Long::longValue).sum();
        assertEquals(10000L, sum);
    }
    
    @Test
    void calculatePercentSplit_roundingCorrection() {
        Map<String, Integer> percentages = Map.of(
                "user1", 33,
                "user2", 33,
                "user3", 34
        );
        
        Map<String, Long> result = SplitCalculator.calculatePercentSplit(10000L, percentages);
        
        // Verify sum equals total exactly
        long sum = result.values().stream().mapToLong(Long::longValue).sum();
        assertEquals(10000L, sum);
    }
    
    @Test
    void calculatePercentSplit_invalidPercentages_throwsException() {
        Map<String, Integer> percentages = Map.of(
                "user1", 50,
                "user2", 30
        );
        
        assertThrows(IllegalArgumentException.class, () ->
                SplitCalculator.calculatePercentSplit(10000L, percentages));
    }
    
    @Test
    void calculateSharesSplit_equalShares() {
        Map<String, Integer> shares = Map.of(
                "user1", 1,
                "user2", 1,
                "user3", 1
        );
        
        Map<String, Long> result = SplitCalculator.calculateSharesSplit(9000L, shares);
        
        assertEquals(3000L, result.get("user1"));
        assertEquals(3000L, result.get("user2"));
        assertEquals(3000L, result.get("user3"));
    }
    
    @Test
    void calculateSharesSplit_unequalShares() {
        Map<String, Integer> shares = Map.of(
                "user1", 2,
                "user2", 1
        );
        
        Map<String, Long> result = SplitCalculator.calculateSharesSplit(9000L, shares);
        
        // 2/3 * 9000 = 6000, 1/3 * 9000 = 3000
        long sum = result.values().stream().mapToLong(Long::longValue).sum();
        assertEquals(9000L, sum);
        assertTrue(result.get("user1") > result.get("user2"));
    }
    
    @Test
    void calculateSharesSplit_zeroShares_throwsException() {
        Map<String, Integer> shares = Map.of(
                "user1", 0,
                "user2", 0
        );
        
        assertThrows(IllegalArgumentException.class, () ->
                SplitCalculator.calculateSharesSplit(10000L, shares));
    }
    
    @Test
    void validateUnequalSplit_valid() {
        Map<String, Long> amounts = Map.of(
                "user1", 5000L,
                "user2", 3000L,
                "user3", 2000L
        );
        
        assertTrue(SplitCalculator.validateUnequalSplit(10000L, amounts));
    }
    
    @Test
    void validateUnequalSplit_invalid() {
        Map<String, Long> amounts = Map.of(
                "user1", 5000L,
                "user2", 3000L,
                "user3", 1000L
        );
        
        assertFalse(SplitCalculator.validateUnequalSplit(10000L, amounts));
    }
}
