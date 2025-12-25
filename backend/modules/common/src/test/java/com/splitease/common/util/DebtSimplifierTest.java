package com.splitease.common.util;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DebtSimplifierTest {
    
    @Test
    void simplifyDebts_twoPartySimple() {
        Map<String, Long> netBalances = new HashMap<>();
        netBalances.put("alice", 5000L);  // owed 50
        netBalances.put("bob", -5000L);   // owes 50
        
        List<DebtSimplifier.Transfer> transfers = DebtSimplifier.simplifyDebts(netBalances);
        
        assertEquals(1, transfers.size());
        assertEquals("bob", transfers.get(0).getFromUserId());
        assertEquals("alice", transfers.get(0).getToUserId());
        assertEquals(5000L, transfers.get(0).getAmountMinor());
    }
    
    @Test
    void simplifyDebts_threePartyChain() {
        // Alice paid 90, Bob paid 0, Carol paid 0
        // Each owes 30
        // Alice: paid 90, owes 30, net +60
        // Bob: paid 0, owes 30, net -30
        // Carol: paid 0, owes 30, net -30
        Map<String, Long> netBalances = new HashMap<>();
        netBalances.put("alice", 6000L);
        netBalances.put("bob", -3000L);
        netBalances.put("carol", -3000L);
        
        List<DebtSimplifier.Transfer> transfers = DebtSimplifier.simplifyDebts(netBalances);
        
        // Should result in 2 transfers to Alice
        assertEquals(2, transfers.size());
        
        long totalToAlice = transfers.stream()
                .filter(t -> t.getToUserId().equals("alice"))
                .mapToLong(DebtSimplifier.Transfer::getAmountMinor)
                .sum();
        assertEquals(6000L, totalToAlice);
    }
    
    @Test
    void simplifyDebts_fourPartyComplex() {
        // More complex scenario with multiple creditors and debtors
        Map<String, Long> netBalances = new HashMap<>();
        netBalances.put("alice", 4000L);   // owed 40
        netBalances.put("bob", 2000L);     // owed 20
        netBalances.put("carol", -3000L);  // owes 30
        netBalances.put("dave", -3000L);   // owes 30
        
        List<DebtSimplifier.Transfer> transfers = DebtSimplifier.simplifyDebts(netBalances);
        
        // Verify total amounts transferred equal total debts
        long totalTransferred = transfers.stream()
                .mapToLong(DebtSimplifier.Transfer::getAmountMinor)
                .sum();
        assertEquals(6000L, totalTransferred);
        
        // Verify all creditors are paid correctly
        long paidToAlice = transfers.stream()
                .filter(t -> t.getToUserId().equals("alice"))
                .mapToLong(DebtSimplifier.Transfer::getAmountMinor)
                .sum();
        assertEquals(4000L, paidToAlice);
        
        long paidToBob = transfers.stream()
                .filter(t -> t.getToUserId().equals("bob"))
                .mapToLong(DebtSimplifier.Transfer::getAmountMinor)
                .sum();
        assertEquals(2000L, paidToBob);
    }
    
    @Test
    void simplifyDebts_allSettled() {
        Map<String, Long> netBalances = new HashMap<>();
        netBalances.put("alice", 0L);
        netBalances.put("bob", 0L);
        
        List<DebtSimplifier.Transfer> transfers = DebtSimplifier.simplifyDebts(netBalances);
        
        assertTrue(transfers.isEmpty());
    }
    
    @Test
    void simplifyDebts_minimizesTransactions() {
        // Circular debt scenario: A owes B, B owes C, C owes A
        // Should simplify to minimal transactions
        Map<String, Long> netBalances = new HashMap<>();
        netBalances.put("alice", 1000L);
        netBalances.put("bob", 0L);
        netBalances.put("carol", -1000L);
        
        List<DebtSimplifier.Transfer> transfers = DebtSimplifier.simplifyDebts(netBalances);
        
        // Should be just 1 transfer: Carol -> Alice
        assertEquals(1, transfers.size());
        assertEquals("carol", transfers.get(0).getFromUserId());
        assertEquals("alice", transfers.get(0).getToUserId());
    }
    
    @Test
    void calculateNetBalances_fromTransfers() {
        List<DebtSimplifier.Transfer> pairwiseDebts = List.of(
                new DebtSimplifier.Transfer("bob", "alice", 5000L),
                new DebtSimplifier.Transfer("carol", "alice", 3000L),
                new DebtSimplifier.Transfer("carol", "bob", 2000L)
        );
        
        Map<String, Long> netBalances = DebtSimplifier.calculateNetBalances(pairwiseDebts);
        
        assertEquals(8000L, netBalances.get("alice"));
        assertEquals(-3000L, netBalances.get("bob")); // owes 5000 to alice, owed 2000 by carol
        assertEquals(-5000L, netBalances.get("carol")); // owes 3000 + 2000
    }
}
