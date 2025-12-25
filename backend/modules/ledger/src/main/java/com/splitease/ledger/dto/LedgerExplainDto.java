package com.splitease.ledger.dto;

import com.splitease.ledger.domain.LedgerEntry;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LedgerExplainDto {
    private UUID userId;
    private String userName;
    private UUID groupId;
    private String groupName;
    private Long netBalanceMinor;
    private String currency;
    private List<LedgerEntryDto> entries;
    private String explanation;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LedgerEntryDto {
        private UUID id;
        private UUID fromUserId;
        private String fromUserName;
        private UUID toUserId;
        private String toUserName;
        private Long amountMinor;
        private String currency;
        private LedgerEntry.LedgerEntryType type;
        private UUID referenceId; // expenseId or settlementId
        private String referenceDescription;
        private Instant createdAt;
    }
}
