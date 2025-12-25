package com.splitease.settlements.dto;

import com.splitease.settlements.domain.Settlement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateSettlementRequest {
    
    @NotNull(message = "Recipient user ID is required")
    private UUID toUserId;
    
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private Long amountMinor;
    
    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be 3 characters")
    private String currency;
    
    private UUID groupId;
    
    private LocalDate settlementDate;
    
    @Size(max = 500, message = "Notes must be at most 500 characters")
    private String notes;
    
    private Settlement.PaymentMethod paymentMethod;
}
