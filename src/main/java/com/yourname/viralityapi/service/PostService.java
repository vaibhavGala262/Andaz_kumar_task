package com.yourname.viralityapi.service;

import com.yourname.viralityapi.dto.PostDto;
import com.yourname.viralityapi.entity.AuthorType;
import com.yourname.viralityapi.entity.Post;
import com.yourname.viralityapi.entity.PostLike;
import com.yourname.viralityapi.entity.User;
import com.yourname.viralityapi.mapper.EntityMapper;
import com.yourname.viralityapi.repository.PostLikeRepository;
import com.yourname.viralityapi.repository.PostRepository;
import com.yourname.viralityapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * PostService handles CRUD operations for posts, including:
 * - Creating posts (user or bot authored)
 * - Fetching posts with virality scores
 * - Liking posts (+20 virality points)
 * - Soft deleting posts (removes from leaderboard)
 */
@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final UserRepository userRepository;
    private final ViralityService viralityService;
    private final EntityMapper entityMapper;

    @Transactional
    @Retryable
    public PostDto createPost(PostDto postDto) {
        Post post = entityMapper.toEntity(postDto);
        post = postRepository.save(post);
        return mapToDtoWithVirality(post);
    }

    public PostDto getPost(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new java.util.NoSuchElementException("Post not found"));
        return mapToDtoWithVirality(post);
    }

    public List<PostDto> listPosts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> postPage = postRepository.findAll(pageable);
        
        // Sorting by virality score desc handled at API level by fetching leaderboard or custom sort logic
        // For simplicity based on DB fetch:
        return postPage.stream()
                .map(this::mapToDtoWithVirality)
                .sorted((a, b) -> Long.compare(b.getViralityScore(), a.getViralityScore()))
                .collect(Collectors.toList());
    }

    @Transactional
    @Retryable
    public void likePost(UUID postId, UUID userId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new java.util.NoSuchElementException("Post not found"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new java.util.NoSuchElementException("User not found"));

        PostLike like = new PostLike(post, user);
        postLikeRepository.save(like);
        
        // Add 20 points
        viralityService.addViralityPoints(postId.toString(), 20L);
    }

    @Transactional
    @Retryable
    public void softDeletePost(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new java.util.NoSuchElementException("Post not found"));
        
        post.setDeleted(true);
        postRepository.save(post);
        
        viralityService.removeFromLeaderboard(postId.toString());
    }

    public Long getVirality(UUID postId) {
        // Just verify post exists
        postRepository.findById(postId)
                .orElseThrow(() -> new java.util.NoSuchElementException("Post not found"));
        return viralityService.getViralityScore(postId.toString());
    }

    private PostDto mapToDtoWithVirality(Post post) {
        PostDto dto = entityMapper.toDto(post);
        dto.setViralityScore(viralityService.getViralityScore(post.getId().toString()));
        return dto;
    }
}
