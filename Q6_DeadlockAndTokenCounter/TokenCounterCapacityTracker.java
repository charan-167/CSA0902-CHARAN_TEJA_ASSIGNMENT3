package Q6_DeadlockAndTokenCounter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Student A Evidence:
 * Records counter buffer size over 100 put/take operations to prove
 * it strictly respects the invariant 0 <= count <= 5 at all times.
 */
public class TokenCounterCapacityTracker {
    private final int capacity = 5;
    private int count = 0;
    private final List<Integer> history = Collections.synchronizedList(new ArrayList<>());
    private volatile boolean violationDetected = false;

    public synchronized void put(int val) throws InterruptedException {
        while (count == capacity) {
            wait();
        }
        count++;
        history.add(count);
        if (count > capacity || count < 0) violationDetected = true;
        notifyAll();
    }

    public synchronized int take() throws InterruptedException {
        while (count == 0) {
            wait();
        }
        int val = count;
        count--;
        history.add(count);
        if (count > capacity || count < 0) violationDetected = true;
        notifyAll();
        return val;
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("--- Verifying Bounded Buffer Invariant (0 <= count <= 5) ---");
        TokenCounterCapacityTracker tracker = new TokenCounterCapacityTracker();

        Thread producer = new Thread(() -> {
            try {
                for (int i = 0; i < 50; i++) tracker.put(i);
            } catch (InterruptedException ignored) {}
        });

        Thread consumer = new Thread(() -> {
            try {
                for (int i = 0; i < 50; i++) tracker.take();
            } catch (InterruptedException ignored) {}
        });

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();

        int min = Collections.min(tracker.history);
        int max = Collections.max(tracker.history);

        System.out.printf("Recorded %d state transitions.%n", tracker.history.size());
        System.out.printf("Minimum count observed: %d (Invariant >= 0 holds: %b)%n", min, min >= 0);
        System.out.printf("Maximum count observed: %d (Invariant <= 5 holds: %b)%n", max, max <= 5);
        System.out.println("Buffer invariant violation detected: " + tracker.violationDetected);
    }
}
