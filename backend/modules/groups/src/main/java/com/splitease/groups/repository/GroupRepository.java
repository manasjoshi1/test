package com.splitease.groups.repository;

import com.splitease.groups.domain.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GroupRepository extends JpaRepository<Group, UUID> {
    
    @Query("SELECT DISTINCT g FROM Group g JOIN g.members m WHERE m.userId = :userId AND g.active = true ORDER BY g.updatedAt DESC")
    List<Group> findByMemberUserId(@Param("userId") UUID userId);
    
    @Query("SELECT g FROM Group g LEFT JOIN FETCH g.members WHERE g.id = :id AND g.active = true")
    Optional<Group> findByIdWithMembers(@Param("id") UUID id);
    
    @Query("SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END FROM GroupMember m WHERE m.group.id = :groupId AND m.userId = :userId")
    boolean isMember(@Param("groupId") UUID groupId, @Param("userId") UUID userId);
}
