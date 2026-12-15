import enums.UserTier;
import model.User;
import service.RateLimiterService;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class App {
    public static void main(String[] args) throws InterruptedException {
        checkConcurrency(new RateLimiterService());
    }

    static void checkConcurrency(RateLimiterService rateLimiterService) throws InterruptedException {
        User premium = new User("user1", UserTier.PREMIUM);
        int threads = 120;

        ExecutorService executorService = Executors.newFixedThreadPool(threads);

        CyclicBarrier barrier = new CyclicBarrier(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int i = 1; i <= threads; i++) {
            final int reqNum = i;
            executorService.submit(() -> {
                try {
                    barrier.await();
                } catch (Exception e) {
                    e.printStackTrace();
                }

                boolean allowed = rateLimiterService.allowRequests(premium);

                System.out.println(Thread.currentThread().getName() + " | Request " + reqNum + " for premiumUser: " + (allowed ? "ALLOWED" : "BLOCKED"));
                latch.countDown();
            });
        }

        latch.await();
        executorService.shutdown();
    }
}
