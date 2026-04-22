package com.yourname.viralityapi.service;

import com.yourname.viralityapi.dto.BotDto;
import com.yourname.viralityapi.entity.Bot;
import com.yourname.viralityapi.mapper.EntityMapper;
import com.yourname.viralityapi.repository.BotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BotService {

    private final BotRepository botRepository;
    private final EntityMapper entityMapper;

    @Transactional
    @Retryable
    public BotDto createBot(BotDto botDto) {
        Bot bot = entityMapper.toEntity(botDto);
        bot = botRepository.save(bot);
        return entityMapper.toDto(bot);
    }
}
