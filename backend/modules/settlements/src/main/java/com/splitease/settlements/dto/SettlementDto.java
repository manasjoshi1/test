package com.splitease.settlements.dto;

import com.splitease.settlements.domain.Settlement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettlementDto {
    private UUID id;
    private UUID fromUserId;
    private String fromUserName;
    private UUID toUserId;
    private String toUserName;
    private Long amountMinor;
    private String currency;
    private UUID groupId;
    private String groupName;
    private LocalDate settlementDate;
    private String notes;
    private Settlement.PaymentMethod paymentMethod;
    private UUID createdBy;
    private Instant createdAt;
}
