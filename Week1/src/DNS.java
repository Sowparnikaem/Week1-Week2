import java.util.*;
import java.util.concurrent.*;

public class DNS {


    private static class DNSEntry {
        String ipAddress;
        long expiryTimeMillis;

        DNSEntry(String ipAddress, int ttlSeconds) {
            this.ipAddress = ipAddress;
            this.expiryTimeMillis = System.currentTimeMillis() + (ttlSeconds * 1000L);
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiryTimeMillis;
        }
    }

    private final int MAX_CAPACITY = 1000;

    private final Map<String, DNSEntry> cache = Collections.synchronizedMap(
            new LinkedHashMap<String, DNSEntry>(MAX_CAPACITY, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
                    return size() > MAX_CAPACITY;
                }
            }
    );

    private double totalRequests = 0;
    private double cacheHits = 0;

    public DNS() {

        ScheduledExecutorService cleaner = Executors.newSingleThreadScheduledExecutor();
        cleaner.scheduleAtFixedRate(this::cleanupExpired, 10, 10, TimeUnit.SECONDS);
    }

    public String resolve(String domain) {
        totalRequests++;
        DNSEntry entry = cache.get(domain);

        if (entry != null) {
            if (!entry.isExpired()) {
                cacheHits++;
                return "Cache HIT -> " + entry.ipAddress;
            } else {
                cache.remove(domain); // Remove expired entry
                return "Cache EXPIRED -> " + queryUpstream(domain);
            }
        }

        return "Cache MISS -> " + queryUpstream(domain);
    }

    private String queryUpstream(String domain) {

        try { Thread.sleep(100); } catch (InterruptedException ignored) {}

        String simulatedIp = "172.217." + new Random().nextInt(256) + ".1";
        int ttl = 300; // 5-minute TTL
        cache.put(domain, new DNSEntry(simulatedIp, ttl));
        return "Query upstream -> " + simulatedIp + " (TTL: " + ttl + "s)";
    }

    public String getCacheStats() {
        if (totalRequests == 0) return "No stats available.";
        double hitRate = (cacheHits / totalRequests) * 100;
        return String.format("Hit Rate: %.1f%%, Total Requests: %d", hitRate, (int)totalRequests);
    }

    private void cleanupExpired() {
        cache.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }

    public static void main(String[] args) {
        DNS dnsServer = new DNS();


        System.out.println("google.com: " + dnsServer.resolve("google.com"));


        System.out.println("google.com: " + dnsServer.resolve("google.com"));


        System.out.println(dnsServer.getCacheStats());
    }
}