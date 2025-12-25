package com.splitease.ledger.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Materialized view of pairwise balances.
 * userA always has smaller UUID to ensure uniqueness.
 * Positive netAmountMinor means userB owes userA.
 */
@Entity
@Table(name = "pair_balances", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_a_id", "user_b_id", "group_id", "currency"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PairBalance {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "user_a_id", nullable = false)
    private UUID userAId;
    
    @Column(name = "user_b_id", nullable = false)
    private UUID userBId;
    
    @Column(name = "group_id")
    private UUID groupId; // null for overall balance
    
    @Column(name = "net_amount_minor", nullable = false)
    @Builder.Default
    private Long netAmountMinor = 0L;
    
    @Column(length = 3, nullable = false)
    private String currency;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    
    /**
     * Create a normalized pair (userA < userB by UUID comparison).
     */
    public static PairBalance createNormalized(UUID user1, UUID user2, UUID groupId, String currency) {
        UUID userA, userB;
        if (user1.compareTo(user2) < 0) {
            userA = user1;
            userB = user2;
        } else {
            userA = user2;
            userB = user1;
        }
        
        return PairBalance.builder()
                .userAId(userA)
                .userBId(userB)
                .groupId(groupId)
                .currency(currency)
                .netAmountMinor(0L)
                .build();
    }
    
    /**
     * Update balance when user1 transfers amount to user2.
     * If user1 == userA, this decreases the balance (userB owes less).
     * If user1 == userB, this increases the balance (userB owes more).
     */
    public void applyTransfer(UUID fromUser, UUID toUser, long amount) {
        if (fromUser.equals(userAId) && toUser.equals(userBId)) {
            // A pays B -> B owes A less
            this.netAmountMinor -= amount;
        } else if (fromUser.equals(userBId) && toUser.equals(userAId)) {
            // B pays A -> B owes A more (or less if settling)
            this.netAmountMinor += amount;
        }
    }
}
