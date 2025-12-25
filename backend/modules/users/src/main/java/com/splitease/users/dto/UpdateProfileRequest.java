package com.splitease.users.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {
    @Size(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
    private String name;
    
    @Size(min = 3, max = 3, message = "Currency must be 3 characters")
    private String defaultCurrency;
    
    @Size(max = 10, message = "Locale must be at most 10 characters")
    private String locale;
}
