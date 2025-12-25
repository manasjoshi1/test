package com.splitease.users.service;

import com.splitease.common.exception.ResourceNotFoundException;
import com.splitease.users.domain.User;
import com.splitease.users.dto.UpdateProfileRequest;
import com.splitease.users.dto.UserDto;
import com.splitease.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    
    @Override
    @Transactional(readOnly = true)
    public UserDto getUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        return mapToDto(user);
    }
    
    @Override
    @Transactional(readOnly = true)
    public UserDto getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return mapToDto(user);
    }
    
    @Override
    @Transactional
    public UserDto updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getDefaultCurrency() != null) {
            user.setDefaultCurrency(request.getDefaultCurrency().toUpperCase());
        }
        if (request.getLocale() != null) {
            user.setLocale(request.getLocale());
        }
        
        User saved = userRepository.save(user);
        return mapToDto(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getUsersByIds(List<UUID> userIds) {
        return userRepository.findByIdIn(userIds).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    
    private UserDto mapToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .defaultCurrency(user.getDefaultCurrency())
                .locale(user.getLocale())
                .avatarUrl(user.getAvatarUrl())
                .build();
    }
}
