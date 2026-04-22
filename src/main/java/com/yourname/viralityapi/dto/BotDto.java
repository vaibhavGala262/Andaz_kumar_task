package com.yourname.viralityapi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class BotDto {
    private UUID id;
    
    @NotBlank(message = "Name is mandatory")
    private String name;
    
    private String personaDescription;
    private Instant createdAt;
}
