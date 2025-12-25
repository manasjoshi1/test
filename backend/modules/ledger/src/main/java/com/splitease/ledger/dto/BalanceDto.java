package com.splitease.ledger.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BalanceDto {
    private UUID userId;
    private String userName;
    private Long totalOwedMinor;  // Positive means you are owed
    private Long totalOwingMinor; // Positive means you owe
    private Long netBalanceMinor; // Positive means net owed to you
    private String currency;
    private List<PairBalanceDto> balances;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PairBalanceDto {
        private UUID otherUserId;
        private String otherUserName;
        private Long amountMinor; // Positive means they owe you
        private String currency;
        private UUID groupId;
        private String groupName;
    }
}
