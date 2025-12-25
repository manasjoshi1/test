package com.splitease.expenses.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "expense_shares")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseShare {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expense_id", nullable = false)
    private Expense expense;
    
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    
    @Column(name = "paid_amount_minor", nullable = false)
    @Builder.Default
    private Long paidAmountMinor = 0L;
    
    @Column(name = "owed_amount_minor", nullable = false)
    @Builder.Default
    private Long owedAmountMinor = 0L;
    
    // For PERCENT split type
    @Column
    private Integer percentage;
    
    // For SHARES split type
    @Column(name = "share_count")
    private Integer shareCount;
}
