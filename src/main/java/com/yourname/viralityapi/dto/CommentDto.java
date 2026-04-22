package com.yourname.viralityapi.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.yourname.viralityapi.entity.AuthorType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CommentDto {
    private UUID id;
    
    @NotNull
    private UUID authorId;

    @NotNull
    private AuthorType authorType;

    @NotBlank
    private String content;

    private int depthLevel;
    
    private UUID parentCommentId;
    private Instant createdAt;

    // For nested tree structure representation
    private List<CommentDto> replies = new ArrayList<>();
}
