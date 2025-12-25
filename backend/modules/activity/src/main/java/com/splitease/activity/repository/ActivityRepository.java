package com.splitease.activity.repository;

import com.splitease.activity.domain.ActivityItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ActivityRepository extends JpaRepository<ActivityItem, UUID> {
    
    Page<ActivityItem> findByGroupIdOrderByCreatedAtDesc(UUID groupId, Pageable pageable);
    
    @Query("SELECT a FROM ActivityItem a WHERE a.groupId IN " +
           "(SELECT gm.group.id FROM GroupMember gm WHERE gm.userId = :userId) " +
           "ORDER BY a.createdAt DESC")
    Page<ActivityItem> findByUserGroups(@Param("userId") UUID userId, Pageable pageable);
    
    Page<ActivityItem> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
}
