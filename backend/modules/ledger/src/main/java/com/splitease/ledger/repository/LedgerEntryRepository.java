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
    
    @Query("SELECT le FROM LedgerEntry le WHERE le.fromUserId = :userId OR le.toUserId = :userId ORDER BY le.createdAt DESC")
    List<LedgerEntry> findByUserId(@Param("userId") UUID userId);
    
    @Query("SELECT le FROM LedgerEntry le WHERE le.groupId = :groupId AND (le.fromUserId = :userId OR le.toUserId = :userId) ORDER BY le.createdAt DESC")
    List<LedgerEntry> findByGroupIdAndUserId(@Param("groupId") UUID groupId, @Param("userId") UUID userId);
    
    @Query("SELECT le FROM LedgerEntry le WHERE " +
           "((le.fromUserId = :user1 AND le.toUserId = :user2) OR (le.fromUserId = :user2 AND le.toUserId = :user1)) " +
           "ORDER BY le.createdAt DESC")
    List<LedgerEntry> findByUserPair(@Param("user1") UUID user1, @Param("user2") UUID user2);
    
    @Query("SELECT le FROM LedgerEntry le WHERE le.groupId = :groupId AND " +
           "((le.fromUserId = :user1 AND le.toUserId = :user2) OR (le.fromUserId = :user2 AND le.toUserId = :user1)) " +
           "ORDER BY le.createdAt DESC")
    List<LedgerEntry> findByGroupIdAndUserPair(@Param("groupId") UUID groupId, @Param("user1") UUID user1, @Param("user2") UUID user2);
}
