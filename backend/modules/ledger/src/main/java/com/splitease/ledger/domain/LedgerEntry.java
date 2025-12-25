package com.splitease.ledger.domain;

import com.splitease.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "ledger_entries", indexes = {
    @Index(name = "idx_ledger_group", columnList = "group_id"),
    @Index(name = "idx_ledger_expense", columnList = "expense_id"),
    @Index(name = "idx_ledger_from_user", columnList = "from_user_id"),
    @Index(name = "idx_ledger_to_user", columnList = "to_user_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LedgerEntry extends BaseEntity {
    
    @Column(name = "from_user_id", nullable = false)
    private UUID fromUserId;
    
    @Column(name = "to_user_id", nullable = false)
    private UUID toUserId;
    
    @Column(name = "amount_minor", nullable = false)
    private Long amountMinor;
    
    @Column(length = 3, nullable = false)
    private String currency;
    
    @Column(name = "group_id")
    private UUID groupId;
    
    @Column(name = "expense_id")
    private UUID expenseId;
    
    @Column(name = "settlement_id")
    private UUID settlementId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LedgerEntryType type;
    
    @Column
    private String description;
    
    public enum LedgerEntryType {
        EXPENSE,
        EXPENSE_REVERSAL,
        SETTLEMENT
    }
}
