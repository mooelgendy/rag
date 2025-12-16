package com.elgendy.rag.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimitingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitingFilter.class);
    private static final String HEADER_NAME = "X-API-KEY";

    private final Map<String, RequestCounter> counters = new ConcurrentHashMap<>();
    private final long requestsPerMinute;
    private final long windowMillis = 60_000L;

    public RateLimitingFilter(long requestsPerMinute) {
        this.requestsPerMinute = requestsPerMinute;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        try {
            String path = request.getRequestURI();
            if (path.startsWith("/actuator/health") ||
                    path.startsWith("/v3/api-docs") ||
                    path.startsWith("/swagger-ui") ||
                    path.equals("/")) {
                filterChain.doFilter(request, response);
                return;
            }

            String apiKey = request.getHeader(HEADER_NAME);
            if (!StringUtils.hasText(apiKey)) {
                apiKey = request.getRemoteAddr();
            }

            long now = System.currentTimeMillis();
            RequestCounter counter = counters.computeIfAbsent(apiKey, k -> new RequestCounter(now, 0));

            synchronized (counter) {
                if (now - counter.windowStart >= windowMillis) {
                    // reset window
                    counter.windowStart = now;
                    counter.count = 0;
                }

                if (counter.count >= requestsPerMinute) {
                    log.warn("Rate limit exceeded for key={}", apiKey);
                    response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\":\"too_many_requests\",\"message\":\"Rate limit exceeded\"}");
                    return;
                }

                counter.count++;
            }

            filterChain.doFilter(request, response);
        } catch (Exception e) {
            log.error("Error in rate limiting filter", e);
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"internal_error\",\"message\":\"An unexpected error occurred\"}");
        }
    }

    private static class RequestCounter {
        long windowStart;
        long count;

        RequestCounter(long windowStart, long count) {
            this.windowStart = windowStart;
            this.count = count;
        }
    }
}


