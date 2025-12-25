package com.splitease.settlements.repository;

import com.splitease.settlements.domain.Settlement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SettlementRepository extends JpaRepository<Settlement, UUID> {
    
    Page<Settlement> findByGroupIdOrderBySettlementDateDesc(UUID groupId, Pageable pageable);
    
    @Query("SELECT s FROM Settlement s WHERE s.fromUserId = :userId OR s.toUserId = :userId ORDER BY s.settlementDate DESC")
    Page<Settlement> findByUserId(@Param("userId") UUID userId, Pageable pageable);
    
    @Query("SELECT s FROM Settlement s WHERE s.groupId = :groupId AND (s.fromUserId = :userId OR s.toUserId = :userId) ORDER BY s.settlementDate DESC")
    Page<Settlement> findByGroupIdAndUserId(@Param("groupId") UUID groupId, @Param("userId") UUID userId, Pageable pageable);
}
