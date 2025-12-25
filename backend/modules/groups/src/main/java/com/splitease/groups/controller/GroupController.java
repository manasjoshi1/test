package com.splitease.groups.controller;

import com.splitease.common.dto.ApiResponse;
import com.splitease.groups.dto.AddMemberRequest;
import com.splitease.groups.dto.CreateGroupRequest;
import com.splitease.groups.dto.GroupDto;
import com.splitease.groups.service.GroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
@Tag(name = "Groups", description = "Group management endpoints")
public class GroupController {
    
    private final GroupService groupService;
    
    @PostMapping
    @Operation(summary = "Create a new group")
    public ResponseEntity<ApiResponse<GroupDto>> createGroup(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody CreateGroupRequest request) {
        GroupDto group = groupService.createGroup(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(group, "Group created successfully"));
    }
    
    @GetMapping
    @Operation(summary = "Get all groups for current user")
    public ResponseEntity<ApiResponse<List<GroupDto>>> getUserGroups(
            @AuthenticationPrincipal UUID userId) {
        List<GroupDto> groups = groupService.getUserGroups(userId);
        return ResponseEntity.ok(ApiResponse.success(groups));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get group by ID")
    public ResponseEntity<ApiResponse<GroupDto>> getGroupById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId) {
        GroupDto group = groupService.getGroupById(id, userId);
        return ResponseEntity.ok(ApiResponse.success(group));
    }
    
    @PostMapping("/{id}/members")
    @Operation(summary = "Add member to group")
    public ResponseEntity<ApiResponse<GroupDto>> addMember(
            @PathVariable UUID id,
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody AddMemberRequest request) {
        GroupDto group = groupService.addMember(id, userId, request);
        return ResponseEntity.ok(ApiResponse.success(group, "Member added successfully"));
    }
    
    @DeleteMapping("/{id}/members/{memberId}")
    @Operation(summary = "Remove member from group")
    public ResponseEntity<ApiResponse<Void>> removeMember(
            @PathVariable UUID id,
            @PathVariable UUID memberId,
            @AuthenticationPrincipal UUID userId) {
        groupService.removeMember(id, userId, memberId);
        return ResponseEntity.ok(ApiResponse.success(null, "Member removed successfully"));
    }
}
