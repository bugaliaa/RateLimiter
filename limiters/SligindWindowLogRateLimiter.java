package limiters;

import enums.RateLimiterType;
import model.RateLimitConfig;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class SligindWindowLogRateLimiter extends RateLimiter {
    public Map<String, Queue<Long>> requestLog = new ConcurrentHashMap<>();

    public SligindWindowLogRateLimiter(RateLimitConfig config) {
        super(config, RateLimiterType.SLIDING_WINDOW_LOG);
    }

    @Override
    public boolean allowRequests(String userId) {
        AtomicBoolean allowed = new AtomicBoolean(false);
        long now = System.currentTimeMillis() / 1000;

        requestLog.compute(userId, (id, log) -> {
           if (log == null) log = new ArrayDeque<>();

           while (!log.isEmpty() && (now - log.peek()) >= config.getWindowInSeconds()) {
                log.poll();
           }

           if (log.size() < config.getMaxRequests()) {
               log.add(now);
               allowed.set(true);
           }

           return log;
        });

        return allowed.get();
    }
}
