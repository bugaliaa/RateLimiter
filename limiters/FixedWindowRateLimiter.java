package limiters;

import enums.RateLimiterType;
import model.RateLimitConfig;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class FixedWindowRateLimiter extends RateLimiter {
    public Map<String, Integer> requestCount = new ConcurrentHashMap<>();
    public Map<String, Long> windowStart = new HashMap<>();

    public FixedWindowRateLimiter(RateLimitConfig config) {
        super(config, RateLimiterType.FIXED_WINDOW);
    }

    @Override
    public boolean allowRequests(String userId) {
        AtomicBoolean allowed = new AtomicBoolean(false);
        long currentRequestWindow = System.currentTimeMillis() / 1000;

        requestCount.compute(userId, (id, count) -> {
            long lastRequestTime = windowStart.getOrDefault(id, currentRequestWindow);

            if (lastRequestTime != currentRequestWindow) {
                windowStart.put(id, currentRequestWindow);
                allowed.set(true);
                return 1;
            }

            if (count == null) count = 0;

            if (count < config.getMaxRequests()) {
                allowed.set(true);
                return count + 1;
            }

            return count;
        });

        return allowed.get();
    }
}
