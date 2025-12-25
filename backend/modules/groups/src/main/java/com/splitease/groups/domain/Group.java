package com.splitease.groups.domain;

import com.splitease.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "groups")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Group extends BaseEntity {
    
    @Column(nullable = false)
    private String name;
    
    @Column
    private String description;
    
    @Column(length = 3)
    @Builder.Default
    private String currency = "USD";
    
    @Column
    private String imageUrl;
    
    @Column(nullable = false)
    private UUID createdBy;
    
    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<GroupMember> members = new HashSet<>();
    
    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;
    
    public void addMember(UUID userId) {
        GroupMember member = GroupMember.builder()
                .group(this)
                .userId(userId)
                .build();
        members.add(member);
    }
    
    public void removeMember(UUID userId) {
        members.removeIf(m -> m.getUserId().equals(userId));
    }
    
    public boolean hasMember(UUID userId) {
        return members.stream().anyMatch(m -> m.getUserId().equals(userId));
    }
}
