package ecommerce.ecommerceapp.ratelimit;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Order(1) // run before the JWT filter chain work so abusive clients are rejected cheaply
public class RateLimitFilter extends HttpServlet implements Filter {

    // One bucket per client key (IP here; swap to username/API-key as needed).
    // ConcurrentHashMap because the filter is hit by many request threads in parallel;
    // computeIfAbsent gives us atomic, lock-minimal bucket creation per key.
    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    private Bucket newBucket() {
        // 100 requests per minute, refilled greedily. This is the per-client ceiling
        // that protects the backend from a single client saturating the thread pool /
        // DB connection pool during the 100+ concurrent-user stress test.
        Bandwidth limit = Bandwidth.builder()
                .capacity(100)
                .refillGreedy(100, Duration.ofMinutes(1))
                .build();
        return Bucket.builder().addLimit(limit).build();
    }

    private String clientKey(HttpServletRequest req) {
        String fwd = req.getHeader("X-Forwarded-For");
        return (fwd != null && !fwd.isBlank()) ? fwd.split(",")[0].trim() : req.getRemoteAddr();
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        Bucket bucket = buckets.computeIfAbsent(clientKey(req), k -> newBucket());

        // tryConsume(1) is atomic within the bucket; no external synchronization needed.
        if (bucket.tryConsume(1)) {
            chain.doFilter(request, response);
        } else {
            res.setStatus(429); // Too Many Requests
            res.setHeader("Retry-After", "60");
            res.getWriter().write("{\"error\":\"Rate limit exceeded\"}");
        }
    }
}
