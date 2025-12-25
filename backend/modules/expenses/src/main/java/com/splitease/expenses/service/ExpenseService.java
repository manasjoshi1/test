package com.splitease.expenses.service;

import com.splitease.common.dto.PagedResponse;
import com.splitease.expenses.dto.CreateExpenseRequest;
import com.splitease.expenses.dto.ExpenseDto;

import java.util.UUID;

public interface ExpenseService {
    ExpenseDto createExpense(UUID userId, CreateExpenseRequest request);
    ExpenseDto getExpenseById(UUID expenseId, UUID userId);
    ExpenseDto updateExpense(UUID expenseId, UUID userId, CreateExpenseRequest request);
    void deleteExpense(UUID expenseId, UUID userId);
    PagedResponse<ExpenseDto> getExpenses(UUID userId, UUID groupId, int page, int size);
}
