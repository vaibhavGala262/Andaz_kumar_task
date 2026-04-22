package com.yourname.viralityapi.service;

import com.yourname.viralityapi.exception.GuardrailException;
import com.yourname.viralityapi.util.RedisKeyConstants;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * GuardrailService provides atomic guardrails using Redis Lua scripts.
 * Implements:
 * - Horizontal Cap: Max 100 bot comments per post
 * - Vertical Cap: Max depth level 20 for nested comments
 * - Cooldown Cap: 10-minute cooldown between bot-to-user interactions
 */
@Service
@RequiredArgsConstructor
public class GuardrailService {

    private final StringRedisTemplate stringRedisTemplate;
    private final MeterRegistry meterRegistry;

    private static final String HORIZONTAL_CAP_LUA =
            "local count = redis.call('INCR', KEYS[1])\n" +
            "if count > tonumber(ARGV[1]) then\n" +
            "  redis.call('DECR', KEYS[1])\n" +
            "  return 0\n" +
            "end\n" +
            "return count";

    /**
     * Checks all guardrails before allowing a bot comment.
     *
     * @param postId        the post ID
     * @param botId         the bot ID
     * @param targetUserId the target user ID
     * @param depthLevel   the comment depth level
     * @throws GuardrailException if any guardrail is breached
     */
    public void checkAllGuardrails(String postId, String botId, String targetUserId, int depthLevel) {
        checkVerticalCap(depthLevel);
        checkBotCooldown(botId, targetUserId);
        checkHorizontalCap(postId);
    }

    private void checkVerticalCap(int depthLevel) {
        if (depthLevel > 20) {
            throw new GuardrailException("MAX_DEPTH_EXCEEDED", Map.of("maxDepth", 20));
        }
    }

    private void checkHorizontalCap(String postId) {
        RedisScript<Long> script = new DefaultRedisScript<>(HORIZONTAL_CAP_LUA, Long.class);
        String key = String.format(RedisKeyConstants.POST_BOT_COUNT, postId);
        
        Long result = stringRedisTemplate.execute(script, Collections.singletonList(key), "100");
        
        if (result == null || result == 0) {
            meterRegistry.counter("total_bot_comments_blocked").increment();
            throw new GuardrailException("BOT_REPLY_LIMIT_REACHED", Map.of("limit", 100));
        }
    }

    private void checkBotCooldown(String botId, String targetUserId) {
        String key = String.format(RedisKeyConstants.COOLDOWN_BOT_HUMAN, botId, targetUserId);
        
        // SET NX EX 600
        Boolean success = stringRedisTemplate.opsForValue().setIfAbsent(key, "1", 600, TimeUnit.SECONDS);
        
        if (Boolean.FALSE.equals(success)) {
            Long ttl = stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
            throw new GuardrailException("BOT_COOLDOWN_ACTIVE", Map.of("retryAfterSeconds", ttl != null ? ttl : 600));
        }
    }
}
