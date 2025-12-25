package com.splitease.ledger.repository;

import com.splitease.ledger.domain.PairBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PairBalanceRepository extends JpaRepository<PairBalance, UUID> {
    
    @Query("SELECT pb FROM PairBalance pb WHERE " +
           "((pb.userAId = :user1 AND pb.userBId = :user2) OR (pb.userAId = :user2 AND pb.userBId = :user1)) " +
           "AND ((:groupId IS NULL AND pb.groupId IS NULL) OR pb.groupId = :groupId) " +
           "AND pb.currency = :currency")
    Optional<PairBalance> findByUserPairAndGroupAndCurrency(
            @Param("user1") UUID user1, 
            @Param("user2") UUID user2, 
            @Param("groupId") UUID groupId,
            @Param("currency") String currency);
    
    @Query("SELECT pb FROM PairBalance pb WHERE (pb.userAId = :userId OR pb.userBId = :userId) AND pb.groupId IS NULL AND pb.netAmountMinor != 0")
    List<PairBalance> findOverallBalancesForUser(@Param("userId") UUID userId);
    
    @Query("SELECT pb FROM PairBalance pb WHERE (pb.userAId = :userId OR pb.userBId = :userId) AND pb.groupId = :groupId AND pb.netAmountMinor != 0")
    List<PairBalance> findGroupBalancesForUser(@Param("userId") UUID userId, @Param("groupId") UUID groupId);
    
    @Query("SELECT pb FROM PairBalance pb WHERE pb.groupId = :groupId AND pb.netAmountMinor != 0")
    List<PairBalance> findAllGroupBalances(@Param("groupId") UUID groupId);
}
