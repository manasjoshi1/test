package com.splitease.groups.dto;

import com.splitease.users.dto.UserDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupDto {
    private UUID id;
    private String name;
    private String description;
    private String currency;
    private String imageUrl;
    private UUID createdBy;
    private List<MemberDto> members;
    private Instant createdAt;
    private Long userBalance; // Current user's balance in this group (minor units)
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MemberDto {
        private UUID userId;
        private String name;
        private String email;
        private String avatarUrl;
        private Instant joinedAt;
    }
}
