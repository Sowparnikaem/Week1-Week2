import java.util.*;
import java.util.concurrent.*;

public class Plagiarism {


    private final Map<String, Set<String>> ngramIndex = new ConcurrentHashMap<>();


    private final Map<String, Integer> docSizes = new ConcurrentHashMap<>();


    public void indexDocument(String docId, String content) {
        List<String> ngrams = getNGrams(content, 5);
        docSizes.put(docId, ngrams.size());

        for (String gram : ngrams) {
            ngramIndex.computeIfAbsent(gram, k -> ConcurrentHashMap.newKeySet()).add(docId);
        }
    }


    public void analyzeDocument(String newDocId, String content) {
        List<String> ngrams = getNGrams(content, 5);
        int totalNGrams = ngrams.size();


        Map<String, Integer> matchCounts = new HashMap<>();

        for (String gram : ngrams) {
            Set<String> matches = ngramIndex.get(gram);
            if (matches != null) {
                for (String otherDocId : matches) {
                    matchCounts.put(otherDocId, matchCounts.getOrDefault(otherDocId, 0) + 1);
                }
            }
        }

        System.out.println("=== Analysis for " + newDocId + " ===");
        System.out.println("Extracted " + totalNGrams + " n-grams.");

        for (Map.Entry<String, Integer> entry : matchCounts.entrySet()) {
            String otherDocId = entry.getKey();
            int matches = entry.getValue();
            double similarity = (double) matches / totalNGrams * 100;

            String status = similarity > 50 ? "PLAGIARISM DETECTED" :
                    similarity > 10 ? "SUSPICIOUS" : "OK";

            System.out.printf("→ Found %d matches with %s. Similarity: %.1f%% (%s)%n",
                    matches, otherDocId, similarity, status);
        }
    }


    private List<String> getNGrams(String text, int n) {
        String[] words = text.toLowerCase().replaceAll("[^a-zA-Z ]", "").split("\\s+");
        List<String> ngrams = new ArrayList<>();
        for (int i = 0; i <= words.length - n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < n; j++) {
                sb.append(words[i + j]).append(" ");
            }
            ngrams.add(sb.toString().trim());
        }
        return ngrams;
    }

    public static void main(String[] args) {
        Plagiarism detector = new Plagiarism();


        detector.indexDocument("essay_089.txt", "The quick brown fox jumps over the lazy dog often");
        detector.indexDocument("essay_092.txt", "Data structures are essential for efficient software development and performance");


        String newSubmission = "Data structures are essential for efficient software design and performance";
        detector.analyzeDocument("student_submission.txt", newSubmission);
    }
}