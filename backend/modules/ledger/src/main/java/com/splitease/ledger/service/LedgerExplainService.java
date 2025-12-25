package com.splitease.ledger.service;

import com.splitease.ledger.dto.LedgerExplainDto;

import java.util.UUID;

public interface LedgerExplainService {
    LedgerExplainDto explainBalance(UUID userId, UUID groupId, UUID otherUserId);
}
