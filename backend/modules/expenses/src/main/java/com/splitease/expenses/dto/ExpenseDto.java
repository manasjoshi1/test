package com.splitease.expenses.dto;

import com.splitease.expenses.domain.Expense;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseDto {
    private UUID id;
    private String description;
    private Long totalAmountMinor;
    private String currency;
    private LocalDate expenseDate;
    private UUID groupId;
    private String groupName;
    private UUID createdBy;
    private String createdByName;
    private Expense.SplitType splitType;
    private String category;
    private String notes;
    private UUID receiptFileId;
    private String receiptUrl;
    private List<ShareDto> shares;
    private Instant createdAt;
    private Instant updatedAt;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShareDto {
        private UUID userId;
        private String userName;
        private Long paidAmountMinor;
        private Long owedAmountMinor;
        private Integer percentage;
        private Integer shareCount;
    }
}
