package com.splitease.groups.service;

import com.splitease.groups.dto.AddMemberRequest;
import com.splitease.groups.dto.CreateGroupRequest;
import com.splitease.groups.dto.GroupDto;

import java.util.List;
import java.util.UUID;

public interface GroupService {
    GroupDto createGroup(UUID userId, CreateGroupRequest request);
    List<GroupDto> getUserGroups(UUID userId);
    GroupDto getGroupById(UUID groupId, UUID userId);
    GroupDto addMember(UUID groupId, UUID requestingUserId, AddMemberRequest request);
    void removeMember(UUID groupId, UUID requestingUserId, UUID memberUserId);
    boolean isMember(UUID groupId, UUID userId);
    void validateMembership(UUID groupId, UUID userId);
}
