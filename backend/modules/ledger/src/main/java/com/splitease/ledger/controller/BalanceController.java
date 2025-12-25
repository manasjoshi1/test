package com.splitease.ledger.controller;

import com.splitease.common.dto.ApiResponse;
import com.splitease.ledger.dto.BalanceDto;
import com.splitease.ledger.dto.LedgerExplainDto;
import com.splitease.ledger.dto.SimplifiedDebtDto;
import com.splitease.ledger.service.LedgerExplainService;
import com.splitease.ledger.service.LedgerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/balances")
@RequiredArgsConstructor
@Tag(name = "Balances", description = "Balance and debt endpoints")
public class BalanceController {
    
    private final LedgerService ledgerService;
    private final LedgerExplainService ledgerExplainService;
    
    @GetMapping("/overall")
    @Operation(summary = "Get overall balance for current user")
    public ResponseEntity<ApiResponse<BalanceDto>> getOverallBalance(
            @AuthenticationPrincipal UUID userId) {
        BalanceDto balance = ledgerService.getOverallBalance(userId);
        return ResponseEntity.ok(ApiResponse.success(balance));
    }
    
    @GetMapping("/group/{groupId}")
    @Operation(summary = "Get balance for current user in a group")
    public ResponseEntity<ApiResponse<BalanceDto>> getGroupBalance(
            @PathVariable UUID groupId,
            @AuthenticationPrincipal UUID userId) {
        BalanceDto balance = ledgerService.getGroupBalance(userId, groupId);
        return ResponseEntity.ok(ApiResponse.success(balance));
    }
    
    @GetMapping("/group/{groupId}/simplified")
    @Operation(summary = "Get simplified debts for a group")
    public ResponseEntity<ApiResponse<List<SimplifiedDebtDto>>> getSimplifiedDebts(
            @PathVariable UUID groupId) {
        List<SimplifiedDebtDto> debts = ledgerService.getSimplifiedDebts(groupId);
        return ResponseEntity.ok(ApiResponse.success(debts));
    }
    
    @GetMapping("/explain")
    @Operation(summary = "Explain how a balance was calculated - the ledger trail")
    public ResponseEntity<ApiResponse<LedgerExplainDto>> explainBalance(
            @AuthenticationPrincipal UUID userId,
            @RequestParam(required = false) UUID groupId,
            @RequestParam(required = false) UUID otherUserId) {
        LedgerExplainDto explanation = ledgerExplainService.explainBalance(userId, groupId, otherUserId);
        return ResponseEntity.ok(ApiResponse.success(explanation));
    }
}
