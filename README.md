# Virality API Microservice

A highly concurrent, Spring Boot 3.x based microservice demonstrating advanced Redis guardrails, Lua scripts for true atomicity, smart batching for notifications, and Spring Data Envers for audit logging.

## Architecture

```text
       [ Clients / Postman ] -> (RateLimitInterceptor)
                |
                v
       [ REST Controllers ] -> (DTO Mapping via MapStruct)
                |
                v
       [ Service Layer ]
        /      |      \
       |       |       \ -> [ GuardrailService ] (Redis Lua Scripts: Atomic Checks)
       |       |        \ -> [ ViralityService ] (Leaderboard Sorted Sets)
       |       |
       v       v
[ JPA Repository ]  [ NotificationService ]
       |            (Push to Redis Lists if on cooldown)
       v                    |
[ PostgreSQL ]              | -> [ NotificationSweeper ] (Cron job batches & pops from Redis)
```

## Features Implemented
1. **Database Schema & REST API**: Envers auditing, DTO patterns via MapStruct.
2. **Redis Guardrails**:
   - **Horizontal Cap**: Lua script guarantees exact atomic increments for Bot Reply Count (Cap at 100).
   - **Vertical Cap**: Checks max depth limits for nested comments.
   - **Cooldown Cap**: SET NX EX guarantees unique bot-to-user interactions within a 10-minute window.
3. **Smart Notification Batching**: Cron scanner running every 5 mins parses Redis List keys matching `user:*:pending_notifs`. Group push logs for condensed notifications.
4. **Leaderboards**: Redis Sorted Set manages live ranking using `LEADERBOARD_POSTS`.
5. **Rate Limiting**: Custom Interceptor backed by Redis strings caps endpoints to 60 req/min.

## Setup Instructions

1. **Start the Infrastructure (PostgreSQL 16 & Redis 7)**
```bash
docker-compose up -d
```

2. **Run the Application**
```bash
mvn spring-boot:run
```

3. **Access the API Documentation**
Navigate to `http://localhost:8080/swagger-ui.html`

4. **Access Health & Metrics**
- Health: `http://localhost:8080/actuator/health`
- Metrics: `http://localhost:8080/actuator/metrics/app.total_bot_comments_blocked`

## Redis Key Schema

| Key Pattern | Data Structure | Purpose |
| ----------- | -------------- | ------- |
| `post:{id}:virality_score` | String (Integer) | Tracks total points (+1 Bot, +20 Like, +50 Comment). |
| `post:{id}:bot_count` | String (Integer) | Tracks horizontal comment cap (100) via Lua. |
| `cooldown:bot_{id}:human_{id}` | String | Enforces 10-minute cooldown using `SET NX EX`. |
| `user:{id}:notif_cooldown` | String | 15-minute notification push cooldown. |
| `user:{id}:pending_notifs` | List | Unsent batch messages queued via `RPUSH`. |
| `leaderboard:posts` | Sorted Set | Ranks posts by mapped virality score. |
| `ratelimit:{ip}` | String (Integer) | Interceptor IP window limiting. |

## Concurrency Testing (Apache Bench)

To test the Lua Atomic limit on bot count (horizontal cap):
```bash
# Save a valid JSON to comment.json, then:
ab -n 500 -c 50 -T 'application/json' -p comment.json "http://localhost:8080/api/posts/{postId}/comments"
```
Because of the `EVAL` script execution inside `GuardrailService`, exactly 100 replies will return `201 Created` and exactly 400 replies will return `429 Too Many Requests`. No race conditions.
