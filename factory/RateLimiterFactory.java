package factory;

import enums.RateLimiterType;
import limiters.FixedWindowRateLimiter;
import limiters.RateLimiter;
import limiters.SligindWindowLogRateLimiter;
import limiters.TokenBucketRateLimiter;
import model.RateLimitConfig;

public class RateLimiterFactory {

    public static RateLimiter createRateLimiter(RateLimiterType type, RateLimitConfig config) {
        if (type.equals(RateLimiterType.TOKEN_BUCKET)) {
            return new TokenBucketRateLimiter(config);
        }

        if (type.equals(RateLimiterType.SLIDING_WINDOW_LOG)) {
            return new SligindWindowLogRateLimiter(config);
        }

        if (type.equals(RateLimiterType.FIXED_WINDOW)) {
            return new FixedWindowRateLimiter(config);
        }

        throw new IllegalArgumentException("Unknows Rate limiter type: " + type);
    }
}
