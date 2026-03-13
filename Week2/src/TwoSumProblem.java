import java.util.*;

public class TwoSumProblem {

    static class Transaction {
        int id;
        int amount;
        String merchant;
        long timestamp; // epoch seconds
        String accountId;

        Transaction(int id, int amount, String merchant, long timestamp, String accountId) {
            this.id = id;
            this.amount = amount;
            this.merchant = merchant;
            this.timestamp = timestamp;
            this.accountId = accountId;
        }

        @Override
        public String toString() { return "ID:" + id + " ($" + amount + ")"; }
    }


    public List<String> findTwoSum(List<Transaction> transactions, int target) {
        List<String> results = new ArrayList<>();

        Map<Integer, Transaction> seen = new HashMap<>();

        for (Transaction tx : transactions) {
            int complement = target - tx.amount;
            if (seen.containsKey(complement)) {
                results.add("(" + seen.get(complement) + ", " + tx + ")");
            }
            seen.put(tx.amount, tx);
        }
        return results;
    }


    public List<String> detectDuplicates(List<Transaction> transactions) {
        List<String> duplicates = new ArrayList<>();

        Map<String, Transaction> registry = new HashMap<>();

        for (Transaction tx : transactions) {
            String key = tx.amount + ":" + tx.merchant;
            if (registry.containsKey(key)) {
                Transaction original = registry.get(key);
                if (!original.accountId.equals(tx.accountId)) {
                    duplicates.add("Duplicate alert: " + original + " and " + tx);
                }
            }
            registry.put(key, tx);
        }
        return duplicates;
    }


    public List<List<Transaction>> findKSum(List<Transaction> transactions, int k, int target, int start) {
        List<List<Transaction>> res = new ArrayList<>();
        if (start == transactions.size()) return res;


        if (k == 2) {
            Map<Integer, Transaction> seen = new HashMap<>();
            for (int i = start; i < transactions.size(); i++) {
                Transaction tx = transactions.get(i);
                int complement = target - tx.amount;
                if (seen.containsKey(complement)) {
                    res.add(new ArrayList<>(Arrays.asList(seen.get(complement), tx)));
                }
                seen.put(tx.amount, tx);
            }
            return res;
        }


        for (int i = start; i < transactions.size(); i++) {
            List<List<Transaction>> subsets = findKSum(transactions, k - 1, target - transactions.get(i).amount, i + 1);
            for (List<Transaction> subset : subsets) {
                subset.add(0, transactions.get(i));
                res.add(subset);
            }
        }
        return res;
    }

    public static void main(String[] args) {
        TwoSumProblem system = new TwoSumProblem();
        List<Transaction> txList = Arrays.asList(
                new Transaction(1, 500, "Store A", 1000, "Acc1"),
                new Transaction(2, 300, "Store B", 1100, "Acc2"),
                new Transaction(3, 200, "Store C", 1200, "Acc3"),
                new Transaction(4, 500, "Store A", 1300, "Acc4") // Duplicate of ID 1
        );

        System.out.println("Two Sum (500): " + system.findTwoSum(txList, 500));
        System.out.println("Duplicates: " + system.detectDuplicates(txList));
        System.out.println("3-Sum (1000): " + system.findKSum(txList, 3, 1000, 0));
    }
}