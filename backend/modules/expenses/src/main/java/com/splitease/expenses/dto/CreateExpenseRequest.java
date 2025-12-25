package com.splitease.expenses.dto;

import com.splitease.expenses.domain.Expense;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateExpenseRequest {
    
    @NotBlank(message = "Description is required")
    @Size(max = 200, message = "Description must be at most 200 characters")
    private String description;
    
    @NotNull(message = "Total amount is required")
    @Positive(message = "Total amount must be positive")
    private Long totalAmountMinor;
    
    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be 3 characters")
    private String currency;
    
    private LocalDate expenseDate;
    
    private UUID groupId;
    
    @NotNull(message = "Split type is required")
    private Expense.SplitType splitType;
    
    @Size(max = 50, message = "Category must be at most 50 characters")
    private String category;
    
    @Size(max = 500, message = "Notes must be at most 500 characters")
    private String notes;
    
    private UUID receiptFileId;
    
    @NotEmpty(message = "At least one payer is required")
    @Valid
    private List<PayerShare> payers;
    
    @NotEmpty(message = "At least one participant is required")
    @Valid
    private List<ParticipantShare> participants;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PayerShare {
        @NotNull(message = "User ID is required")
        private UUID userId;
        
        @NotNull(message = "Amount is required")
        @PositiveOrZero(message = "Amount must be non-negative")
        private Long amountMinor;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParticipantShare {
        @NotNull(message = "User ID is required")
        private UUID userId;
        
        // For UNEQUAL
        private Long amountMinor;
        
        // For PERCENT
        @Min(value = 0, message = "Percentage must be non-negative")
        @Max(value = 100, message = "Percentage must be at most 100")
        private Integer percentage;
        
        // For SHARES
        @PositiveOrZero(message = "Share count must be non-negative")
        private Integer shareCount;
    }
}
