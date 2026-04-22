package com.yourname.viralityapi.interceptor;

import com.yourname.viralityapi.exception.RateLimitException;
import com.yourname.viralityapi.util.RedisKeyConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${app.rate-limit.requests-per-minute:60}")
    private long maxRequestsPerMinute;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String uri = request.getRequestURI();
        if (!uri.startsWith("/api/")) {
            return true; // Exclude non-api endpoints
        }

        String clientIp = getClientIp(request);
        String key = String.format(RedisKeyConstants.RATE_LIMIT_IP, clientIp);

        Long currentRequests = redisTemplate.opsForValue().increment(key);
        if (currentRequests != null && currentRequests == 1) {
            redisTemplate.expire(key, 60, TimeUnit.SECONDS);
        }

        if (currentRequests != null && currentRequests > maxRequestsPerMinute) {
            throw new RateLimitException("Rate limit exceeded. Try again in 60 seconds.");
        }

        return true;
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
}
