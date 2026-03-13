import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;


public class API {

    private final int MAX_TOKENS = 1000;
    private final long WINDOW_SECONDS = 3600; // 1 hour
    private final double REFILL_RATE = (double) MAX_TOKENS / WINDOW_SECONDS;


    private final Map<String, TokenBucket> clientBuckets = new ConcurrentHashMap<>();

    private static class TokenBucket {
        double tokens;
        long lastRefillTimestamp;

        TokenBucket(double tokens) {
            this.tokens = tokens;
            this.lastRefillTimestamp = System.currentTimeMillis();
        }
    }


    public synchronized String checkRateLimit(String clientId) {
        long now = System.currentTimeMillis();


        TokenBucket bucket = clientBuckets.computeIfAbsent(clientId, k -> new TokenBucket(MAX_TOKENS));

        synchronized (bucket) {

            long elapsedMillis = now - bucket.lastRefillTimestamp;
            double tokensToAdd = (elapsedMillis / 1000.0) * REFILL_RATE;

            bucket.tokens = Math.min(MAX_TOKENS, bucket.tokens + tokensToAdd);
            bucket.lastRefillTimestamp = now;


            if (bucket.tokens >= 1.0) {
                bucket.tokens -= 1.0;
                return "Allowed (" + (int) Math.floor(bucket.tokens) + " requests remaining)";
            } else {
                long secondsToWait = (long) Math.ceil((1.0 - bucket.tokens) / REFILL_RATE);
                return "Denied (0 requests remaining, retry after " + secondsToWait + "s)";
            }
        }
    }


    public Map<String, Object> getRateLimitStatus(String clientId) {
        TokenBucket bucket = clientBuckets.get(clientId);
        Map<String, Object> status = new HashMap<>();

        if (bucket == null) {
            status.put("used", 0);
            status.put("limit", MAX_TOKENS);
        } else {
            status.put("used", MAX_TOKENS - (int) bucket.tokens);
            status.put("limit", MAX_TOKENS);
            status.put("reset_at", bucket.lastRefillTimestamp + (WINDOW_SECONDS * 1000));
        }
        return status;
    }

    public static void main(String[] args) {
        API gateway = new API();
        String client = "abc123";


        System.out.println(gateway.checkRateLimit(client));
        System.out.println(gateway.checkRateLimit(client));


        System.out.println("Status: " + gateway.getRateLimitStatus(client));
    }
}