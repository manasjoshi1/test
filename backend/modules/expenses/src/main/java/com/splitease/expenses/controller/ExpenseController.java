package com.splitease.expenses.controller;

import com.splitease.common.dto.ApiResponse;
import com.splitease.common.dto.PagedResponse;
import com.splitease.expenses.dto.CreateExpenseRequest;
import com.splitease.expenses.dto.ExpenseDto;
import com.splitease.expenses.service.ExpenseService;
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
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
@Tag(name = "Expenses", description = "Expense management endpoints")
public class ExpenseController {
    
    private final ExpenseService expenseService;
    
    @PostMapping
    @Operation(summary = "Create a new expense")
    public ResponseEntity<ApiResponse<ExpenseDto>> createExpense(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody CreateExpenseRequest request) {
        ExpenseDto expense = expenseService.createExpense(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(expense, "Expense created successfully"));
    }
    
    @GetMapping
    @Operation(summary = "Get expenses (optionally filtered by group)")
    public ResponseEntity<ApiResponse<PagedResponse<ExpenseDto>>> getExpenses(
            @AuthenticationPrincipal UUID userId,
            @RequestParam(required = false) UUID groupId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PagedResponse<ExpenseDto> expenses = expenseService.getExpenses(userId, groupId, page, size);
        return ResponseEntity.ok(ApiResponse.success(expenses));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get expense by ID")
    public ResponseEntity<ApiResponse<ExpenseDto>> getExpenseById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId) {
        ExpenseDto expense = expenseService.getExpenseById(id, userId);
        return ResponseEntity.ok(ApiResponse.success(expense));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update an expense")
    public ResponseEntity<ApiResponse<ExpenseDto>> updateExpense(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody CreateExpenseRequest request) {
        ExpenseDto expense = expenseService.updateExpense(id, userId, request);
        return ResponseEntity.ok(ApiResponse.success(expense, "Expense updated successfully"));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an expense")
    public ResponseEntity<ApiResponse<Void>> deleteExpense(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId) {
        expenseService.deleteExpense(id, userId);
        return ResponseEntity.ok(ApiResponse.success(null, "Expense deleted successfully"));
    }
}
