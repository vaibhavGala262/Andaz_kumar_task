package com.yourname.viralityapi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class UserDto {
    private UUID id;
    
    @NotBlank(message = "Username is mandatory")
    private String username;
    
    private boolean isPremium;
    private Instant createdAt;
}
