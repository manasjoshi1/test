package com.splitease.users.service;

import com.splitease.users.dto.UpdateProfileRequest;
import com.splitease.users.dto.UserDto;

import java.util.List;
import java.util.UUID;

public interface UserService {
    UserDto getUserById(UUID userId);
    UserDto getUserByEmail(String email);
    UserDto updateProfile(UUID userId, UpdateProfileRequest request);
    List<UserDto> getUsersByIds(List<UUID> userIds);
    boolean existsByEmail(String email);
}
