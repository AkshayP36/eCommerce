package com.akshay.product.filters;

import com.akshay.product.services.cache.CacheService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final CacheService cacheService;

    public RateLimitFilter(CacheService cacheService) {
        this.cacheService = cacheService;
    }

    private static final int LIMIT = 5;
    private static final Duration WINDOW = Duration.ofMinutes(1);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {


        String ip = request.getRemoteAddr();
        String key = "RATE_LIMIT::" + ip;

        Long count = cacheService.incrementRequestCount(key, WINDOW);

        if (count > LIMIT) {
            response.setStatus(429);
            response.getWriter().write("Too many requests. Try again later.");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
