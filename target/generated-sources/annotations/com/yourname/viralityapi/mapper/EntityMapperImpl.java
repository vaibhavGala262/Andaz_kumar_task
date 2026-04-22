package com.yourname.viralityapi.mapper;

import com.yourname.viralityapi.dto.BotDto;
import com.yourname.viralityapi.dto.CommentDto;
import com.yourname.viralityapi.dto.PostDto;
import com.yourname.viralityapi.dto.UserDto;
import com.yourname.viralityapi.entity.Bot;
import com.yourname.viralityapi.entity.Comment;
import com.yourname.viralityapi.entity.Post;
import com.yourname.viralityapi.entity.User;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-22T22:33:04+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.9 (Oracle Corporation)"
)
@Component
public class EntityMapperImpl implements EntityMapper {

    @Override
    public UserDto toDto(User user) {
        if ( user == null ) {
            return null;
        }

        UserDto userDto = new UserDto();

        userDto.setId( user.getId() );
        userDto.setUsername( user.getUsername() );
        userDto.setPremium( user.isPremium() );
        userDto.setCreatedAt( user.getCreatedAt() );

        return userDto;
    }

    @Override
    public User toEntity(UserDto userDto) {
        if ( userDto == null ) {
            return null;
        }

        User user = new User();

        user.setId( userDto.getId() );
        user.setCreatedAt( userDto.getCreatedAt() );
        user.setUsername( userDto.getUsername() );
        user.setPremium( userDto.isPremium() );

        return user;
    }

    @Override
    public BotDto toDto(Bot bot) {
        if ( bot == null ) {
            return null;
        }

        BotDto botDto = new BotDto();

        botDto.setId( bot.getId() );
        botDto.setName( bot.getName() );
        botDto.setPersonaDescription( bot.getPersonaDescription() );
        botDto.setCreatedAt( bot.getCreatedAt() );

        return botDto;
    }

    @Override
    public Bot toEntity(BotDto botDto) {
        if ( botDto == null ) {
            return null;
        }

        Bot bot = new Bot();

        bot.setId( botDto.getId() );
        bot.setCreatedAt( botDto.getCreatedAt() );
        bot.setName( botDto.getName() );
        bot.setPersonaDescription( botDto.getPersonaDescription() );

        return bot;
    }

    @Override
    public PostDto toDto(Post post) {
        if ( post == null ) {
            return null;
        }

        PostDto postDto = new PostDto();

        postDto.setId( post.getId() );
        postDto.setAuthorId( post.getAuthorId() );
        postDto.setAuthorType( post.getAuthorType() );
        postDto.setContent( post.getContent() );
        postDto.setCreatedAt( post.getCreatedAt() );

        return postDto;
    }

    @Override
    public Post toEntity(PostDto postDto) {
        if ( postDto == null ) {
            return null;
        }

        Post post = new Post();

        post.setId( postDto.getId() );
        post.setCreatedAt( postDto.getCreatedAt() );
        post.setAuthorId( postDto.getAuthorId() );
        post.setAuthorType( postDto.getAuthorType() );
        post.setContent( postDto.getContent() );

        return post;
    }

    @Override
    public CommentDto toDto(Comment comment) {
        if ( comment == null ) {
            return null;
        }

        CommentDto commentDto = new CommentDto();

        commentDto.setId( comment.getId() );
        commentDto.setAuthorId( comment.getAuthorId() );
        commentDto.setAuthorType( comment.getAuthorType() );
        commentDto.setContent( comment.getContent() );
        commentDto.setDepthLevel( comment.getDepthLevel() );
        commentDto.setParentCommentId( comment.getParentCommentId() );
        commentDto.setCreatedAt( comment.getCreatedAt() );

        return commentDto;
    }

    @Override
    public Comment toEntity(CommentDto commentDto) {
        if ( commentDto == null ) {
            return null;
        }

        Comment comment = new Comment();

        comment.setId( commentDto.getId() );
        comment.setCreatedAt( commentDto.getCreatedAt() );
        comment.setAuthorId( commentDto.getAuthorId() );
        comment.setAuthorType( commentDto.getAuthorType() );
        comment.setContent( commentDto.getContent() );
        comment.setDepthLevel( commentDto.getDepthLevel() );
        comment.setParentCommentId( commentDto.getParentCommentId() );

        return comment;
    }
}
