package com.splitease.activity.controller;

import com.splitease.activity.dto.ActivityDto;
import com.splitease.activity.service.ActivityService;
import com.splitease.common.dto.ApiResponse;
import com.splitease.common.dto.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
@Tag(name = "Activity", description = "Activity feed endpoints")
public class ActivityController {
    
    private final ActivityService activityService;
    
    @GetMapping
    @Operation(summary = "Get activity feed (personal or group)")
    public ResponseEntity<ApiResponse<PagedResponse<ActivityDto>>> getActivity(
            @AuthenticationPrincipal UUID userId,
            @RequestParam(required = false) UUID groupId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        PagedResponse<ActivityDto> activity;
        if (groupId != null) {
            activity = activityService.getGroupActivity(groupId, userId, page, size);
        } else {
            activity = activityService.getUserActivity(userId, page, size);
        }
        
        return ResponseEntity.ok(ApiResponse.success(activity));
    }
}
