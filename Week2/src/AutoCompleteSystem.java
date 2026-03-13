import java.util.*;
import java.util.concurrent.*;

public class AutoCompleteSystem {


    private static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();

        List<String> topSuggestions = new ArrayList<>();

        int frequency = 0;
    }

    private final TrieNode root = new TrieNode();

    private final Map<String, Integer> globalFrequencies = new ConcurrentHashMap<>();


    public void updateFrequency(String query) {
        int newFreq = globalFrequencies.getOrDefault(query, 0) + 1;
        globalFrequencies.put(query, newFreq);


        TrieNode current = root;
        for (char c : query.toCharArray()) {
            current.children.putIfAbsent(c, new TrieNode());
            current = current.children.get(c);
            updateTopSuggestions(current, query);
        }
        current.frequency = newFreq;
    }


    private void updateTopSuggestions(TrieNode node, String query) {
        if (!node.topSuggestions.contains(query)) {
            node.topSuggestions.add(query);
        }


        node.topSuggestions.sort((a, b) -> {
            int freqA = globalFrequencies.getOrDefault(a, 0);
            int freqB = globalFrequencies.getOrDefault(b, 0);
            return freqB != freqA ? freqB - freqA : a.compareTo(b);
        });


        if (node.topSuggestions.size() > 10) {
            node.topSuggestions.remove(node.topSuggestions.size() - 1);
        }
    }


    public List<String> search(String prefix) {
        TrieNode current = root;
        for (char c : prefix.toCharArray()) {
            if (!current.children.containsKey(c)) {
                return Collections.emptyList();
            }
            current = current.children.get(c);
        }
        return current.topSuggestions;
    }

    public static void main(String[] args) {
        AutoCompleteSystem sys = new AutoCompleteSystem();


        sys.updateFrequency("java tutorial");
        sys.updateFrequency("java tutorial"); // Higher frequency
        sys.updateFrequency("javascript");
        sys.updateFrequency("java download");


        System.out.println("Suggestions for 'jav': " + sys.search("jav"));


        sys.updateFrequency("java 21 features");
        System.out.println("Updated 'jav': " + sys.search("jav"));
    }
}