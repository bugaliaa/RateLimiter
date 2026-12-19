# RateLimiter

A Java implementation of common rate-limiter algorithms. The project demonstrates fixed-window, sliding-window-log, and token-bucket limiters, including tier-based configuration and concurrent request handling.

## Algorithms

| Algorithm | Behavior |
| --- | --- |
| Fixed window | Allows up to a configured number of requests in each fixed second |
| Sliding window log | Tracks request timestamps and removes expired entries |
| Token bucket | Refills tokens based on elapsed time and allows a request when a token is available |

## Default Configuration

`RateLimiterService` uses the following configuration:

| User tier | Algorithm | Limit |
| --- | --- | --- |
| `FREE` | Token bucket | 10 requests per 60 seconds |
| `PREMIUM` | Fixed window | 100 requests per 60 seconds |

## Project Structure

```text
App.java                         Entry point and concurrency example
enums/                           Limiter types and user tiers
factory/                         Rate limiter factory
limiters/                        Limiter implementations
model/                           Configuration and user models
service/                         Tier-based limiter service
```

## Requirements

- Java Development Kit (JDK) 8 or newer

## Build and Run

From the repository root, compile the sources and run the demo:

```bash
javac $(find . -name "*.java")
java App
```

The demo starts 120 concurrent requests for a premium user and prints whether each request was allowed or blocked. Because the premium limiter allows 100 requests in a fixed window, 20 requests should be blocked.

## Usage

Create a user and ask `RateLimiterService` whether a request is allowed:

```java
import enums.UserTier;
import model.User;
import service.RateLimiterService;

public class Example {
    public static void main(String[] args) {
        RateLimiterService service = new RateLimiterService();
        User user = new User("user1", UserTier.PREMIUM);

        boolean allowed = service.allowRequests(user);
        System.out.println(allowed ? "ALLOWED" : "BLOCKED");
    }
}
```

## Direct Limiter Configuration

Use the factory to construct a limiter with a custom request limit and window duration:

```java
import enums.RateLimiterType;
import factory.RateLimiterFactory;
import limiters.RateLimiter;
import model.RateLimitConfig;

RateLimiter limiter = RateLimiterFactory.createRateLimiter(
    RateLimiterType.SLIDING_WINDOW_LOG,
    new RateLimitConfig(100, 60)
);

boolean allowed = limiter.allowRequests("user1");
```
