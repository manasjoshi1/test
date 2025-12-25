package com.splitease.settlements.controller;

import com.splitease.common.dto.ApiResponse;
import com.splitease.common.dto.PagedResponse;
import com.splitease.settlements.dto.CreateSettlementRequest;
import com.splitease.settlements.dto.SettlementDto;
import com.splitease.settlements.service.SettlementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/settlements")
@RequiredArgsConstructor
@Tag(name = "Settlements", description = "Settlement payment endpoints")
public class SettlementController {
    
    private final SettlementService settlementService;
    
    @PostMapping
    @Operation(summary = "Record a settlement payment")
    public ResponseEntity<ApiResponse<SettlementDto>> createSettlement(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody CreateSettlementRequest request) {
        SettlementDto settlement = settlementService.createSettlement(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(settlement, "Settlement recorded successfully"));
    }
    
    @GetMapping
    @Operation(summary = "Get settlements (optionally filtered by group)")
    public ResponseEntity<ApiResponse<PagedResponse<SettlementDto>>> getSettlements(
            @AuthenticationPrincipal UUID userId,
            @RequestParam(required = false) UUID groupId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PagedResponse<SettlementDto> settlements = settlementService.getSettlements(userId, groupId, page, size);
        return ResponseEntity.ok(ApiResponse.success(settlements));
    }
}
