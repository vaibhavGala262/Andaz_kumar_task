package com.yourname.viralityapi.service;

import com.yourname.viralityapi.dto.PostDto;
import com.yourname.viralityapi.entity.Post;
import com.yourname.viralityapi.mapper.EntityMapper;
import com.yourname.viralityapi.repository.PostRepository;
import com.yourname.viralityapi.util.RedisKeyConstants;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ViralityService {

    private final StringRedisTemplate stringRedisTemplate;
    private final MeterRegistry meterRegistry;
    private final PostRepository postRepository;
    private final EntityMapper entityMapper;

    /**
     * Adds virality points to a post and updates the leaderboard.
     *
     * @param postId  the post ID
     * @param points the points to add (+1 Bot, +20 Like, +50 Comment)
     */
    public void addViralityPoints(String postId, long points) {
        String viralityKey = String.format(RedisKeyConstants.POST_VIRALITY_SCORE, postId);

        Long newValue = stringRedisTemplate.opsForValue().increment(viralityKey, points);
        if (newValue != null) {
            stringRedisTemplate.opsForZSet().add(RedisKeyConstants.LEADERBOARD_POSTS, postId, (double) newValue);
            meterRegistry.counter("total_virality_updates").increment();
        }
    }

    /**
     * Gets the virality score for a post.
     *
     * @param postId the post ID
     * @return the virality score
     */
    public long getViralityScore(String postId) {
        String viralityKey = String.format(RedisKeyConstants.POST_VIRALITY_SCORE, postId);
        String score = stringRedisTemplate.opsForValue().get(viralityKey);
        return score != null ? Long.parseLong(score) : 0L;
    }

    /**
     * Removes a post from the leaderboard.
     *
     * @param postId the post ID
     */
    public void removeFromLeaderboard(String postId) {
        stringRedisTemplate.opsForZSet().remove(RedisKeyConstants.LEADERBOARD_POSTS, postId);
    }

    /**
     * Gets the top posts by virality score with full post details.
     *
     * @param limit the number of posts to return
     * @return list of PostDto with virality scores
     */
    public List<PostDto> getTopLeaderboard(int limit) {
        Set<String> topPostIds = stringRedisTemplate.opsForZSet().reverseRange(RedisKeyConstants.LEADERBOARD_POSTS, 0, limit - 1);

        if (topPostIds == null || topPostIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<Post> posts = postRepository.findAllById(topPostIds.stream()
                .map(UUID::fromString)
                .collect(Collectors.toList()));

        return posts.stream()
                .map(post -> {
                    PostDto dto = entityMapper.toDto(post);
                    dto.setViralityScore(getViralityScore(post.getId().toString()));
                    return dto;
                })
                .sorted((a, b) -> Long.compare(b.getViralityScore(), a.getViralityScore()))
                .collect(Collectors.toList());
    }
}