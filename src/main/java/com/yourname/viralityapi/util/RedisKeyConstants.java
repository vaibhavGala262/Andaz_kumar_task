package com.yourname.viralityapi.util;

public final class RedisKeyConstants {

    private RedisKeyConstants() {
        // Restrict instantiation
    }

    public static final String POST_VIRALITY_SCORE = "post:%s:virality_score";
    public static final String POST_BOT_COUNT = "post:%s:bot_count";
    public static final String COOLDOWN_BOT_HUMAN = "cooldown:bot_%s:human_%s";
    public static final String USER_NOTIF_COOLDOWN = "user:%s:notif_cooldown";
    public static final String USER_PENDING_NOTIFS = "user:%s:pending_notifs";
    public static final String LEADERBOARD_POSTS = "leaderboard:posts";
    public static final String RATE_LIMIT_IP = "ratelimit:%s";
    
    // Pattern to scan for notifications
    public static final String USER_PENDING_NOTIFS_PATTERN = "user:*:pending_notifs";
}
