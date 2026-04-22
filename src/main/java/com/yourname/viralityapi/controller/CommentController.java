package com.yourname.viralityapi.controller;

import com.yourname.viralityapi.dto.ApiResponse;
import com.yourname.viralityapi.dto.CommentDto;
import com.yourname.viralityapi.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CommentDto> addComment(@PathVariable UUID postId, @Valid @RequestBody CommentDto commentDto) {
        return ApiResponse.success(commentService.addComment(postId, commentDto), "Comment added successfully");
    }

    @GetMapping
    public ApiResponse<List<CommentDto>> getNestedComments(@PathVariable UUID postId) {
        return ApiResponse.success(commentService.getNestedComments(postId), "Nested comments retrieved successfully");
    }
}
