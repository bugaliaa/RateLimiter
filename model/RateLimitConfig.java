package model;

public class RateLimitConfig {
    int maxRequests;
    int windowInSeconds;

    public RateLimitConfig(int maxRequests, int windowInSeconds) {
        this.maxRequests = maxRequests;
        this.windowInSeconds = windowInSeconds;
    }

    public int getWindowInSeconds() {
        return this.windowInSeconds;
    }

    public int getMaxRequests() {
        return this.maxRequests;
    }
}
