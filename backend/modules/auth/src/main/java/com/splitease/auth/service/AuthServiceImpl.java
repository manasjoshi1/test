package com.splitease.auth.service;

import com.splitease.auth.dto.AuthResponse;
import com.splitease.auth.dto.LoginRequest;
import com.splitease.auth.dto.RegisterRequest;
import com.splitease.common.exception.UnauthorizedException;
import com.splitease.common.exception.ValidationException;
import com.splitease.users.domain.User;
import com.splitease.users.dto.UserDto;
import com.splitease.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail().toLowerCase())) {
            throw new ValidationException("Email already registered");
        }
        
        User user = User.builder()
                .email(request.getEmail().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .name(request.getName())
                .defaultCurrency(request.getDefaultCurrency() != null ? 
                        request.getDefaultCurrency().toUpperCase() : "USD")
                .build();
        
        User saved = userRepository.save(user);
        log.info("User registered: {}", saved.getEmail());
        
        return buildAuthResponse(saved);
    }
    
    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }
        
        if (!user.isActive()) {
            throw new UnauthorizedException("Account is deactivated");
        }
        
        log.info("User logged in: {}", user.getEmail());
        return buildAuthResponse(user);
    }
    
    @Override
    @Transactional(readOnly = true)
    public UserDto getCurrentUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        return mapToDto(user);
    }
    
    private AuthResponse buildAuthResponse(User user) {
        String token = jwtService.generateToken(user.getId(), user.getEmail());
        
        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationMs() / 1000)
                .user(mapToDto(user))
                .build();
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
