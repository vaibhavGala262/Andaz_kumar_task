package com.yourname.viralityapi.scheduler;

import com.yourname.viralityapi.util.RedisKeyConstants;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationSweeper {

    private final StringRedisTemplate stringRedisTemplate;
    private final MeterRegistry meterRegistry;

    @Scheduled(cron = "0 */5 * * * *")
    public void processNotifications() {
        log.info("[CRON] Starting notification sweep...");
        int processedUsers = 0;

        ScanOptions options = ScanOptions.scanOptions().match(RedisKeyConstants.USER_PENDING_NOTIFS_PATTERN).count(100).build();
        
        try (Cursor<byte[]> cursor = stringRedisTemplate.getConnectionFactory().getConnection()
                .keyCommands().scan(options)) {
            
            while (cursor.hasNext()) {
                String key = new String(cursor.next());
                processUserNotifications(key);
                processedUsers++;
            }
        } catch (Exception e) {
            log.error("[CRON] Error during notification sweep", e);
        }

        log.info("[CRON] Notification sweep complete. Processed {} users.", processedUsers);
    }

    private void processUserNotifications(String key) {
        List<String> messages = stringRedisTemplate.opsForList().range(key, 0, -1);
        
        if (messages != null && !messages.isEmpty()) {
            int totalMessages = messages.size();
            
            // Extract bot name from the first message simply by substring finding since we know the format "Bot '{botName}' replied..."
            String firstMessage = messages.get(0);
            String botName = "UnknownBot";
            int startIdx = firstMessage.indexOf("'");
            if (startIdx != -1) {
                int endIdx = firstMessage.indexOf("'", startIdx + 1);
                if (endIdx != -1) {
                    botName = firstMessage.substring(startIdx + 1, endIdx);
                }
            }

            // Extract userId from key
            String userId = key.split(":")[1];

            if (totalMessages == 1) {
                log.info("[BATCH NOTIFICATION] Summarized Push to user {}: {}", userId, firstMessage);
            } else {
                log.info("[BATCH NOTIFICATION] Summarized Push to user {}: '{}' and {} others interacted with your posts",
                        userId, botName, (totalMessages - 1));
            }
            meterRegistry.counter("notifications_batched").increment(totalMessages);
            stringRedisTemplate.delete(key);
        }
    }
}
