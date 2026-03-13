import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;


public class RealTimeAnalytics {


    private final Map<String, LongAdder> pageViews = new ConcurrentHashMap<>();


    private final Map<String, Set<String>> uniqueVisitors = new ConcurrentHashMap<>();


    private final Map<String, LongAdder> trafficSources = new ConcurrentHashMap<>();

    private long totalEvents = 0;


    public void processEvent(String url, String userId, String source) {

        pageViews.computeIfAbsent(url, k -> new LongAdder()).increment();


        uniqueVisitors.computeIfAbsent(url, k -> ConcurrentHashMap.newKeySet()).add(userId);


        trafficSources.computeIfAbsent(source, k -> new LongAdder()).increment();

        totalEvents++;
    }


    public void getDashboard() {
        System.out.println("\n--- REAL-TIME DASHBOARD (Live) ---");


        PriorityQueue<Map.Entry<String, LongAdder>> topPages = new PriorityQueue<>(
                Comparator.comparingLong(e -> e.getValue().sum())
        );

        for (Map.Entry<String, LongAdder> entry : pageViews.entrySet()) {
            topPages.offer(entry);
            if (topPages.size() > 10) {
                topPages.poll(); // Remove the smallest
            }
        }

        List<Map.Entry<String, LongAdder>> sortedTop = new ArrayList<>(topPages);
        sortedTop.sort((e1, e2) -> Long.compare(e2.getValue().sum(), e1.getValue().sum()));

        System.out.println("Top Pages:");
        int rank = 1;
        for (Map.Entry<String, LongAdder> entry : sortedTop) {
            String url = entry.getKey();
            long views = entry.getValue().sum();
            int unique = uniqueVisitors.get(url).size();
            System.out.printf("%d. %s - %d views (%d unique)%n", rank++, url, views, unique);
        }


        System.out.println("\nTraffic Sources:");
        trafficSources.forEach((source, count) -> {
            double percentage = (count.doubleValue() / totalEvents) * 100;
            System.out.printf("%s: %.1f%%%n", source, percentage);
        });
    }

    public static void main(String[] args) {
        RealTimeAnalytics dashboard = new RealTimeAnalytics();


        dashboard.processEvent("/news/breaking", "user1", "Google");
        dashboard.processEvent("/news/breaking", "user2", "Facebook");
        dashboard.processEvent("/news/breaking", "user1", "Google"); // Non-unique for /news/breaking
        dashboard.processEvent("/sports/final", "user3", "Direct");
        dashboard.processEvent("/weather", "user4", "Google");

        dashboard.getDashboard();
    }
}