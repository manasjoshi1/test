package com.splitease.expenses.domain;

import com.splitease.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "expenses", indexes = {
    @Index(name = "idx_expense_group", columnList = "group_id"),
    @Index(name = "idx_expense_created_by", columnList = "created_by"),
    @Index(name = "idx_expense_date", columnList = "expense_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Expense extends BaseEntity {
    
    @Column(nullable = false)
    private String description;
    
    @Column(name = "total_amount_minor", nullable = false)
    private Long totalAmountMinor;
    
    @Column(length = 3, nullable = false)
    private String currency;
    
    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;
    
    @Column(name = "group_id")
    private UUID groupId;
    
    @Column(name = "created_by", nullable = false)
    private UUID createdBy;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "split_type", nullable = false)
    private SplitType splitType;
    
    @Column
    private String category;
    
    @Column
    private String notes;
    
    @Column(name = "receipt_file_id")
    private UUID receiptFileId;
    
    @OneToMany(mappedBy = "expense", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ExpenseShare> shares = new ArrayList<>();
    
    @Column(nullable = false)
    @Builder.Default
    private boolean deleted = false;
    
    public enum SplitType {
        EQUAL,
        UNEQUAL,
        PERCENT,
        SHARES
    }
    
    public void addShare(ExpenseShare share) {
        shares.add(share);
        share.setExpense(this);
    }
    
    public void clearShares() {
        shares.clear();
    }
}
