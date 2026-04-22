package com.yourname.viralityapi.service;

import com.yourname.viralityapi.dto.CommentDto;
import com.yourname.viralityapi.entity.AuthorType;
import com.yourname.viralityapi.entity.Bot;
import com.yourname.viralityapi.entity.Comment;
import com.yourname.viralityapi.entity.Post;
import com.yourname.viralityapi.mapper.EntityMapper;
import com.yourname.viralityapi.repository.BotRepository;
import com.yourname.viralityapi.repository.CommentRepository;
import com.yourname.viralityapi.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final GuardrailService guardrailService;
    private final ViralityService viralityService;
    private final NotificationService notificationService;
    private final BotRepository botRepository;
    private final EntityMapper entityMapper;

    @Transactional // Opens ONLY after guardrails pass
    @Retryable
    public CommentDto addComment(UUID postId, CommentDto commentDto) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new java.util.NoSuchElementException("Post not found"));

        if (commentDto.getAuthorType() == AuthorType.BOT) {
            String botId = commentDto.getAuthorId().toString();
            String targetUserId = post.getAuthorId().toString(); // simplify to original post author
            
            // Check Redis Guardrails BEFORE inserting
            guardrailService.checkAllGuardrails(postId.toString(), botId, targetUserId, commentDto.getDepthLevel());
            
            // Notify User
            Bot bot = botRepository.findById(commentDto.getAuthorId())
                    .orElseThrow(() -> new java.util.NoSuchElementException("Bot not found"));
            notificationService.notifyUserAboutBotInteraction(targetUserId, bot.getName(), post.getContent());
            
            // Add 1 point for Bot
            viralityService.addViralityPoints(postId.toString(), 1L);
        } else {
            // Add 50 points for Human
            viralityService.addViralityPoints(postId.toString(), 50L);
        }

        Comment comment = entityMapper.toEntity(commentDto);
        comment.setPost(post);
        comment = commentRepository.save(comment);

        return entityMapper.toDto(comment);
    }

    public List<CommentDto> getNestedComments(UUID postId) {
        List<Comment> comments = commentRepository.findByPostIdOrderByCreatedAtAsc(postId);
        List<CommentDto> dtoList = comments.stream().map(entityMapper::toDto).toList();

        // Build Tree structure
        Map<UUID, CommentDto> map = dtoList.stream().collect(Collectors.toMap(CommentDto::getId, c -> c));
        List<CommentDto> rootComments = new ArrayList<>();

        for (CommentDto dto : dtoList) {
            if (dto.getParentCommentId() == null) {
                rootComments.add(dto);
            } else {
                CommentDto parent = map.get(dto.getParentCommentId());
                if (parent != null) {
                    parent.getReplies().add(dto);
                }
            }
        }
        return rootComments;
    }
}
