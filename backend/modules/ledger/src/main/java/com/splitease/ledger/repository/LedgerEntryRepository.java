package com.splitease.ledger.repository;

import com.splitease.ledger.domain.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, UUID> {
    
    List<LedgerEntry> findByExpenseId(UUID expenseId);
    
    List<LedgerEntry> findByGroupId(UUID groupId);
    
    @Query("SELECT le FROM LedgerEntry le WHERE le.fromUserId = :userId OR le.toUserId = :userId")
    List<LedgerEntry> findByUserId(@Param("userId") UUID userId);
    
    @Query("SELECT le FROM LedgerEntry le WHERE le.groupId = :groupId AND (le.fromUserId = :userId OR le.toUserId = :userId)")
    List<LedgerEntry> findByGroupIdAndUserId(@Param("groupId") UUID groupId, @Param("userId") UUID userId);
}
