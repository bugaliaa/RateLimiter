package limiters;

import enums.RateLimiterType;
import model.RateLimitConfig;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class TokenBucketRateLimiter extends RateLimiter {
    public Map<String, Integer> userTokenCount = new ConcurrentHashMap<>();
    public Map<String, Long> lastRefillTime = new HashMap<>();

    public TokenBucketRateLimiter(RateLimitConfig config) {
        super(config, RateLimiterType.TOKEN_BUCKET);
    }

    @Override
    public boolean allowRequests(String userId) {
        AtomicBoolean allowed = new AtomicBoolean(false);
        long now = System.currentTimeMillis();

        userTokenCount.compute(userId, (id, availableTokens) -> {
            int currentTokens = refillTokens(userId, now);

            if (currentTokens > 0) {
                allowed.set(true);
                return currentTokens - 1;
            } else {
                return currentTokens;
            }
        });

        return allowed.get();
    }

    private int refillTokens(String userId, long now) {
        double refillRate = (double) config.getWindowInSeconds() / config.getMaxRequests();

        long lastRefill = lastRefillTime.getOrDefault(userId, now);
        long elapsedTimeInSeconds = (now - lastRefill) / 1000;
        int refillTokens = (int) (elapsedTimeInSeconds / refillRate);

        int currentTokens = userTokenCount.getOrDefault(userId, config.getMaxRequests());
        currentTokens = Math.min(config.getMaxRequests(), refillTokens + currentTokens);

        if (refillTokens > 0) lastRefillTime.put(userId, now);

        return currentTokens;
    }
}
