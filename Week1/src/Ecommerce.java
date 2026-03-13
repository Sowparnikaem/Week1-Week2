import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;


public class Ecommerce {


    private final Map<String, AtomicInteger> stockRegistry = new ConcurrentHashMap<>();


    private final Map<String, Queue<Long>> waitingLists = new ConcurrentHashMap<>();


    public void setInitialStock(String productId, int count) {
        stockRegistry.put(productId, new AtomicInteger(count));
        waitingLists.put(productId, new LinkedBlockingQueue<>());
    }


    public int getAvailableStock(String productId) {
        AtomicInteger stock = stockRegistry.get(productId);
        return (stock != null) ? stock.get() : 0;
    }


    public String purchaseItem(String productId, long userId) {
        AtomicInteger stock = stockRegistry.get(productId);

        if (stock == null) {
            return "Product not found.";
        }


        while (true) {
            int currentStock = stock.get();
            if (currentStock <= 0) {

                Queue<Long> queue = waitingLists.get(productId);
                queue.offer(userId);


                int position = 0;
                int count = 1;
                for (Long id : queue) {
                    if (id == userId) {
                        position = count;
                        break;
                    }
                    count++;
                }
                return "Added to waiting list, position #" + position;
            }


            if (stock.compareAndSet(currentStock, currentStock - 1)) {
                return "Success, " + (currentStock - 1) + " units remaining";
            }

        }
    }


    public static void main(String[] args) {
        Ecommerce flashSale = new Ecommerce();
        String item = "IPHONE15_256GB";


        flashSale.setInitialStock(item, 100);


        System.out.println(flashSale.purchaseItem(item, 12345)); // Success, 99 left


        flashSale.stockRegistry.get(item).set(0);


        System.out.println(flashSale.purchaseItem(item, 99999)); // Position #1
    }
}