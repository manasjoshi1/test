package com.splitease.groups.dto;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddMemberRequest {
    
    @Email(message = "Invalid email format")
    private String email;
    
    private UUID userId;
}
