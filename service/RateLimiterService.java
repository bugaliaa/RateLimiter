package service;

import enums.RateLimiterType;
import enums.UserTier;
import factory.RateLimiterFactory;
import limiters.RateLimiter;
import model.RateLimitConfig;
import model.User;

import java.util.HashMap;
import java.util.Map;

public class RateLimiterService {

    private static final Map<UserTier, RateLimiter> rateLimiterMap = new HashMap<>();

    public RateLimiterService() {
        rateLimiterMap.put(UserTier.FREE,
                RateLimiterFactory.createRateLimiter(RateLimiterType.TOKEN_BUCKET, new RateLimitConfig(10, 60)
                )
        );

        rateLimiterMap.put(UserTier.PREMIUM,
                RateLimiterFactory.createRateLimiter(RateLimiterType.FIXED_WINDOW, new RateLimitConfig(100, 60)
                )
        );
    }

    public boolean allowRequests(User user) {
        RateLimiter rateLimiter = rateLimiterMap.get(user.tier);

        if (rateLimiter == null) {
            throw new IllegalArgumentException("No limiter configured for the user tier: " + user.tier);
        }

        return rateLimiter.allowRequests(user.getUserId());
    }
}
