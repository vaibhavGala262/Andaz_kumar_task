package com.yourname.viralityapi.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.yourname.viralityapi.entity.AuthorType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PostDto {
    private UUID id;
    
    @NotNull(message = "Author is mandatory")
    private UUID authorId;
    
    @NotNull(message = "Author type is mandatory")
    private AuthorType authorType;
    
    @NotBlank(message = "Content cannot be empty")
    private String content;

    private Long viralityScore; // Fetched from Redis

    private Instant createdAt;
}
