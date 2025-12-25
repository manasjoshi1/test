package com.splitease.settlements.service;

import com.splitease.common.dto.PagedResponse;
import com.splitease.settlements.dto.CreateSettlementRequest;
import com.splitease.settlements.dto.SettlementDto;

import java.util.UUID;

public interface SettlementService {
    SettlementDto createSettlement(UUID userId, CreateSettlementRequest request);
    PagedResponse<SettlementDto> getSettlements(UUID userId, UUID groupId, int page, int size);
}
