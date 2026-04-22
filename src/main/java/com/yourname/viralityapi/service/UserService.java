package com.yourname.viralityapi.service;

import com.yourname.viralityapi.dto.UserDto;
import com.yourname.viralityapi.entity.User;
import com.yourname.viralityapi.mapper.EntityMapper;
import com.yourname.viralityapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final EntityMapper entityMapper;

    @Transactional
    @Retryable
    public UserDto createUser(UserDto userDto) {
        User user = entityMapper.toEntity(userDto);
        user = userRepository.save(user);
        return entityMapper.toDto(user);
    }
}
