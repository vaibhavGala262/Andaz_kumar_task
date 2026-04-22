package com.yourname.viralityapi.service;

import com.yourname.viralityapi.util.RedisKeyConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * NotificationService handles user notifications for bot interactions.
 * Uses smart batching: if user is on cooldown, messages are queued to Redis List.
 * The NotificationSweeper cron job processes pending notifications every 5 minutes.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * Notifies a user about a bot interaction.
     * If user is on cooldown (15 min), queues the message for batch processing.
     * Otherwise, logs the immediate notification and sets cooldown.
     *
     * @param userId    the user ID to notify
     * @param botName  the bot name
     * @param postTitle the post title (first 20 chars used in messages)
     */
    public void notifyUserAboutBotInteraction(String userId, String botName, String postTitle) {
        String cooldownKey = String.format(RedisKeyConstants.USER_NOTIF_COOLDOWN, userId);
        String pendingListsKey = String.format(RedisKeyConstants.USER_PENDING_NOTIFS, userId);

        String message = String.format("Bot '%s' replied to your post '%s'", botName, postTitle);

        Boolean isCooldownActive = stringRedisTemplate.hasKey(cooldownKey);

        if (Boolean.TRUE.equals(isCooldownActive)) {
            // Push to pending list
            stringRedisTemplate.opsForList().rightPush(pendingListsKey, message);
        } else {
            // Direct Notification mock
            log.info("[NOTIFICATION] Push sent to user {}: Bot '{}' interacted with your post", userId, botName);
            // Set cooldown for 15 minutes (900 seconds)
            stringRedisTemplate.opsForValue().set(cooldownKey, "1", 900, TimeUnit.SECONDS);
        }
    }
}
