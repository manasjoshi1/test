package com.splitease.users.domain;

import com.splitease.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String passwordHash;
    
    @Column(nullable = false)
    private String name;
    
    @Column(length = 3)
    @Builder.Default
    private String defaultCurrency = "USD";
    
    @Column(length = 10)
    @Builder.Default
    private String locale = "en-US";
    
    @Column
    private String avatarUrl;
    
    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;
}
