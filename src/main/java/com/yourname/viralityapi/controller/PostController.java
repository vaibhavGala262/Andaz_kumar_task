package com.yourname.viralityapi.controller;

import com.yourname.viralityapi.dto.ApiResponse;
import com.yourname.viralityapi.dto.CommentDto;
import com.yourname.viralityapi.dto.PostDto;
import com.yourname.viralityapi.entity.AuthorType;
import com.yourname.viralityapi.entity.Bot;
import com.yourname.viralityapi.repository.BotRepository;
import com.yourname.viralityapi.service.CommentService;
import com.yourname.viralityapi.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final CommentService commentService;
    private final BotRepository botRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PostDto> createPost(@Valid @RequestBody PostDto postDto) {
        return ApiResponse.success(postService.createPost(postDto), "Post created successfully");
    }

    @GetMapping("/{postId}")
    public ApiResponse<PostDto> getPost(@PathVariable UUID postId) {
        return ApiResponse.success(postService.getPost(postId), "Post retrieved successfully");
    }

    @GetMapping
    public ApiResponse<List<PostDto>> listPosts(@RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(postService.listPosts(page, size), "Posts retrieved successfully");
    }

    @PostMapping("/{postId}/like")
    public ApiResponse<Void> likePost(@PathVariable UUID postId, @RequestParam UUID userId) {
        postService.likePost(postId, userId);
        return ApiResponse.success(null, "Post liked successfully");
    }

    @GetMapping("/{postId}/virality")
    public ApiResponse<Long> getViralityScore(@PathVariable UUID postId) {
        return ApiResponse.success(postService.getVirality(postId), "Virality score retrieved successfully");
    }

    @DeleteMapping("/{postId}")
    public ApiResponse<Void> deletePost(@PathVariable UUID postId) {
        postService.softDeletePost(postId);
        return ApiResponse.success(null, "Post soft-deleted successfully");
    }

    // Easter egg bot simulation
    @PostMapping("/{postId}/simulate-bot-reply")
    public ApiResponse<CommentDto> simulateBotReply(@PathVariable UUID postId, @RequestParam UUID botId) {
        Bot bot = botRepository.findById(botId).orElseThrow();
        PostDto post = postService.getPost(postId);
        
        String simulatedContent = String.format("As %s (%s), I'd say: 'Interesting post! %s...'", 
                bot.getName(), bot.getPersonaDescription(), 
                post.getContent().length() > 20 ? post.getContent().substring(0, 20) : post.getContent());

        CommentDto botComment = new CommentDto();
        botComment.setAuthorId(botId);
        botComment.setAuthorType(AuthorType.BOT);
        botComment.setContent(simulatedContent);
        botComment.setDepthLevel(1);

        return ApiResponse.success(commentService.addComment(postId, botComment), "Simulated bot reply added");
    }
}
