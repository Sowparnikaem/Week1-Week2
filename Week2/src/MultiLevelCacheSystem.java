import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class MultiLevelCacheSystem {


    private final int L1_SIZE = 10000;
    private final int L2_SIZE = 100000;
    private final int PROMOTION_THRESHOLD = 5;


    private final Map<String, String> l1Cache = Collections.synchronizedMap(
            new LinkedHashMap<String, String>(L1_SIZE, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > L1_SIZE;
                }
            });


    private final Map<String, String> l2Cache = Collections.synchronizedMap(
            new LinkedHashMap<String, String>(L2_SIZE, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > L2_SIZE;
                }
            });


    private final Map<String, Integer> accessCounts = new ConcurrentHashMap<>();
    private final AtomicLong l1Hits = new AtomicLong(0), l2Hits = new AtomicLong(0), l3Hits = new AtomicLong(0);
    private final AtomicLong totalRequests = new AtomicLong(0);

    public String getVideo(String videoId) {
        totalRequests.incrementAndGet();
        long startTime = System.currentTimeMillis();


        if (l1Cache.containsKey(videoId)) {
            l1Hits.incrementAndGet();
            return "L1 HIT: " + l1Cache.get(videoId) + " (Time: " + (System.currentTimeMillis() - startTime) + "ms)";
        }


        if (l2Cache.containsKey(videoId)) {
            l2Hits.incrementAndGet();
            String data = l2Cache.get(videoId);
            handlePromotion(videoId, data);
            return "L2 HIT: " + data + " (Time: " + (System.currentTimeMillis() - startTime) + "ms)";
        }


        l3Hits.incrementAndGet();
        String data = fetchFromDatabase(videoId);
        l2Cache.put(videoId, data); // Add to L2 initially
        accessCounts.put(videoId, 1);

        return "L3 HIT: " + data + " (Time: " + (System.currentTimeMillis() - startTime) + "ms)";
    }

    private void handlePromotion(String videoId, String data) {
        int count = accessCounts.merge(videoId, 1, Integer::sum);
        if (count >= PROMOTION_THRESHOLD) {
            l1Cache.put(videoId, data); // Promote to L1
            l2Cache.remove(videoId);
            accessCounts.remove(videoId); // Reset count after promotion
        }
    }

    private String fetchFromDatabase(String videoId) {
        try { Thread.sleep(150); } catch (InterruptedException ignored) {} // DB Latency
        return "VideoData_" + videoId;
    }

    public void getStatistics() {
        long total = totalRequests.get();
        if (total == 0) return;

        System.out.println("\n--- Cache Statistics ---");
        System.out.printf("L1 Hit Rate: %.1f%%%n", (l1Hits.get() * 100.0 / total));
        System.out.printf("L2 Hit Rate: %.1f%%%n", (l2Hits.get() * 100.0 / total));
        System.out.printf("L3 Hit Rate: %.1f%%%n", (l3Hits.get() * 100.0 / total));
        System.out.printf("Overall Cache Hit Rate: %.1f%%%n", ((l1Hits.get() + l2Hits.get()) * 100.0 / total));
    }

    public static void main(String[] args) {
        MultiLevelCacheSystem netflix = new MultiLevelCacheSystem();


        System.out.println(netflix.getVideo("movie_1")); // L3 Hit
        for (int i = 0; i < 6; i++) {
            System.out.println(netflix.getVideo("movie_1")); // L2 Hits then L1 Promotion
        }

        netflix.getStatistics();
    }
}