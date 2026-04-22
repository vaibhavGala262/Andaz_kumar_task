package com.yourname.viralityapi.mapper;

import com.yourname.viralityapi.dto.BotDto;
import com.yourname.viralityapi.dto.CommentDto;
import com.yourname.viralityapi.dto.PostDto;
import com.yourname.viralityapi.dto.UserDto;
import com.yourname.viralityapi.entity.Bot;
import com.yourname.viralityapi.entity.Comment;
import com.yourname.viralityapi.entity.Post;
import com.yourname.viralityapi.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EntityMapper {

    UserDto toDto(User user);
    User toEntity(UserDto userDto);

    BotDto toDto(Bot bot);
    Bot toEntity(BotDto botDto);

    @Mapping(target = "viralityScore", ignore = true)
    PostDto toDto(Post post);
    Post toEntity(PostDto postDto);

    @Mapping(target = "replies", ignore = true)
    CommentDto toDto(Comment comment);
    Comment toEntity(CommentDto commentDto);
}
