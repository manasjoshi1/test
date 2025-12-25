package com.splitease.groups.service;

import com.splitease.common.exception.ForbiddenException;
import com.splitease.common.exception.ResourceNotFoundException;
import com.splitease.common.exception.ValidationException;
import com.splitease.groups.domain.Group;
import com.splitease.groups.domain.GroupMember;
import com.splitease.groups.dto.AddMemberRequest;
import com.splitease.groups.dto.CreateGroupRequest;
import com.splitease.groups.dto.GroupDto;
import com.splitease.groups.repository.GroupRepository;
import com.splitease.users.domain.User;
import com.splitease.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupServiceImpl implements GroupService {
    
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    
    @Override
    @Transactional
    public GroupDto createGroup(UUID userId, CreateGroupRequest request) {
        Group group = Group.builder()
                .name(request.getName())
                .description(request.getDescription())
                .currency(request.getCurrency() != null ? request.getCurrency().toUpperCase() : "USD")
                .createdBy(userId)
                .build();
        
        // Add creator as first member
        group.addMember(userId);
        
        // Add additional members if provided
        if (request.getMemberIds() != null) {
            for (UUID memberId : request.getMemberIds()) {
                if (!memberId.equals(userId)) {
                    if (!userRepository.existsById(memberId)) {
                        throw new ValidationException("User not found: " + memberId);
                    }
                    group.addMember(memberId);
                }
            }
        }
        
        Group saved = groupRepository.save(group);
        log.info("Group created: {} by user {}", saved.getId(), userId);
        
        return mapToDto(saved, userId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<GroupDto> getUserGroups(UUID userId) {
        List<Group> groups = groupRepository.findByMemberUserId(userId);
        return groups.stream()
                .map(g -> mapToDto(g, userId))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public GroupDto getGroupById(UUID groupId, UUID userId) {
        Group group = groupRepository.findByIdWithMembers(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group", groupId));
        
        if (!group.hasMember(userId)) {
            throw new ForbiddenException("You are not a member of this group");
        }
        
        return mapToDto(group, userId);
    }
    
    @Override
    @Transactional
    public GroupDto addMember(UUID groupId, UUID requestingUserId, AddMemberRequest request) {
        Group group = groupRepository.findByIdWithMembers(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group", groupId));
        
        if (!group.hasMember(requestingUserId)) {
            throw new ForbiddenException("You are not a member of this group");
        }
        
        UUID userIdToAdd;
        if (request.getUserId() != null) {
            userIdToAdd = request.getUserId();
        } else if (request.getEmail() != null) {
            User user = userRepository.findByEmail(request.getEmail().toLowerCase())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.getEmail()));
            userIdToAdd = user.getId();
        } else {
            throw new ValidationException("Either userId or email must be provided");
        }
        
        if (group.hasMember(userIdToAdd)) {
            throw new ValidationException("User is already a member of this group");
        }
        
        group.addMember(userIdToAdd);
        Group saved = groupRepository.save(group);
        
        log.info("Member {} added to group {} by {}", userIdToAdd, groupId, requestingUserId);
        return mapToDto(saved, requestingUserId);
    }
    
    @Override
    @Transactional
    public void removeMember(UUID groupId, UUID requestingUserId, UUID memberUserId) {
        Group group = groupRepository.findByIdWithMembers(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group", groupId));
        
        if (!group.hasMember(requestingUserId)) {
            throw new ForbiddenException("You are not a member of this group");
        }
        
        if (!group.hasMember(memberUserId)) {
            throw new ValidationException("User is not a member of this group");
        }
        
        // TODO: Check if member has outstanding balances before removal
        
        group.removeMember(memberUserId);
        groupRepository.save(group);
        
        log.info("Member {} removed from group {} by {}", memberUserId, groupId, requestingUserId);
    }
    
    @Override
    public boolean isMember(UUID groupId, UUID userId) {
        return groupRepository.isMember(groupId, userId);
    }
    
    @Override
    public void validateMembership(UUID groupId, UUID userId) {
        if (!isMember(groupId, userId)) {
            throw new ForbiddenException("You are not a member of this group");
        }
    }
    
    private GroupDto mapToDto(Group group, UUID currentUserId) {
        // Get user details for all members
        List<UUID> memberIds = group.getMembers().stream()
                .map(GroupMember::getUserId)
                .collect(Collectors.toList());
        
        Map<UUID, User> userMap = userRepository.findByIdIn(memberIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        
        List<GroupDto.MemberDto> memberDtos = group.getMembers().stream()
                .map(m -> {
                    User user = userMap.get(m.getUserId());
                    return GroupDto.MemberDto.builder()
                            .userId(m.getUserId())
                            .name(user != null ? user.getName() : "Unknown")
                            .email(user != null ? user.getEmail() : null)
                            .avatarUrl(user != null ? user.getAvatarUrl() : null)
                            .joinedAt(m.getJoinedAt())
                            .build();
                })
                .collect(Collectors.toList());
        
        return GroupDto.builder()
                .id(group.getId())
                .name(group.getName())
                .description(group.getDescription())
                .currency(group.getCurrency())
                .imageUrl(group.getImageUrl())
                .createdBy(group.getCreatedBy())
                .members(memberDtos)
                .createdAt(group.getCreatedAt())
                .userBalance(0L) // Will be populated by balance service
                .build();
    }
}
