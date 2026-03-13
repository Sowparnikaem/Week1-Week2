import java.util.*;
import java.util.concurrent.*;

public class SocialMedia {

    // Main registry: Username -> UserID (Simulating 10M users)
    private final Map<String, Integer> userRegistry = new ConcurrentHashMap<>();

    // Popularity tracker: Username -> Attempt Count
    private final Map<String, Integer> attemptTracker = new ConcurrentHashMap<>();

    public SocialMedia() {
        // Pre-populating with some "taken" names for the demo
        userRegistry.put("alice", 101);
        userRegistry.put("bob", 102);
        userRegistry.put("admin", 999);
    }

    public boolean checkAvailability(String username) {
        String key = username.toLowerCase();
        attemptTracker.merge(key, 1, Integer::sum);
        return !userRegistry.containsKey(key);
    }

    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        int suffix = 1;
        while (suggestions.size() < 3) {
            String candidate = username.toLowerCase() + suffix;
            if (!userRegistry.containsKey(candidate)) {
                suggestions.add(candidate);
            }
            suffix++;
        }
        return suggestions;
    }

    public String getMostAttempted() {
        return attemptTracker.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey() + " (" + e.getValue() + " attempts)")
                .orElse("None");
    }

    public static void main(String[] args) {
        SocialMedia system = new SocialMedia();
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Social Media Username Checker ===");
        System.out.println("Type a username to check, or 'stats' for popularity, or 'exit' to quit.");

        while (true) {
            System.out.print("\nEnter Username: ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit")) break;

            if (input.equalsIgnoreCase("stats")) {
                System.out.println("Most Attempted: " + system.getMostAttempted());
                continue;
            }

            if (system.checkAvailability(input)) {
                System.out.println("✅ '" + input + "' is AVAILABLE!");
            } else {
                System.out.println("❌ '" + input + "' is TAKEN.");
                System.out.println("Try these instead: " + system.suggestAlternatives(input));
            }
        }
        scanner.close();
    }
}