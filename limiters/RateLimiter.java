package limiters;

import enums.RateLimiterType;
import model.RateLimitConfig;

public abstract class RateLimiter {
    protected RateLimitConfig config;
    protected RateLimiterType type;

    public RateLimiter(RateLimitConfig config, RateLimiterType type) {
        this.config = config;
        this.type = type;
    }

    public abstract boolean allowRequests(String userId);
}
