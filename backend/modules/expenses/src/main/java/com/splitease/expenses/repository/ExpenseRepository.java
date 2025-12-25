package com.splitease.expenses.repository;

import com.splitease.expenses.domain.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, UUID> {
    
    @Query("SELECT e FROM Expense e LEFT JOIN FETCH e.shares WHERE e.id = :id AND e.deleted = false")
    Optional<Expense> findByIdWithShares(@Param("id") UUID id);
    
    @Query("SELECT e FROM Expense e WHERE e.groupId = :groupId AND e.deleted = false ORDER BY e.expenseDate DESC, e.createdAt DESC")
    Page<Expense> findByGroupId(@Param("groupId") UUID groupId, Pageable pageable);
    
    @Query("SELECT DISTINCT e FROM Expense e JOIN e.shares s WHERE s.userId = :userId AND e.deleted = false ORDER BY e.expenseDate DESC, e.createdAt DESC")
    Page<Expense> findByUserId(@Param("userId") UUID userId, Pageable pageable);
    
    @Query("SELECT DISTINCT e FROM Expense e JOIN e.shares s WHERE e.groupId = :groupId AND s.userId = :userId AND e.deleted = false ORDER BY e.expenseDate DESC")
    Page<Expense> findByGroupIdAndUserId(@Param("groupId") UUID groupId, @Param("userId") UUID userId, Pageable pageable);
}
