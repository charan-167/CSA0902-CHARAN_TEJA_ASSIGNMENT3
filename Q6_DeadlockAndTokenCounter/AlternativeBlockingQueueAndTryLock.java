package Q6_DeadlockAndTokenCounter;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Alternative Concept for Q6:
 * 1. ArrayBlockingQueue<Integer>(5) replacing custom wait()/notifyAll()
 * 2. tryLock(timeout) replacing explicit lock ordering
 */
public class AlternativeBlockingQueueAndTryLock {

    // 1. ArrayBlockingQueue producer-consumer
    public static void testBlockingQueue() throws InterruptedException {
        ArrayBlockingQueue<Integer> queue = new ArrayBlockingQueue<>(5);
        int[] collected = new int[1];

        Thread cook = new Thread(() -> {
            try {
                for (int i = 1; i <= 20; i++) queue.put(i);
            } catch (InterruptedException ignored) {}
        });

        Thread student = new Thread(() -> {
            try {
                for (int i = 1; i <= 20; i++) collected[0] += queue.take();
            } catch (InterruptedException ignored) {}
        });

        cook.start();
        student.start();
        cook.join();
        student.join();

        System.out.printf("ArrayBlockingQueue: Sum of 20 tokens = %d (Expected: 210)%n", collected[0]);
    }

    // 2. Deadlock avoidance using tryLock() with timeout
    static class TimedLockAccount {
        final int id;
        final ReentrantLock lock = new ReentrantLock();

        TimedLockAccount(int id) { this.id = id; }

        public static boolean transfer(TimedLockAccount from, TimedLockAccount to, long timeoutMs)
                throws InterruptedException {
            long stopTime = System.currentTimeMillis() + timeoutMs;
            while (System.currentTimeMillis() < stopTime) {
                if (from.lock.tryLock(10, TimeUnit.MILLISECONDS)) {
                    try {
                        if (to.lock.tryLock(10, TimeUnit.MILLISECONDS)) {
                            try {
                                // Transfer executed safely
                                return true;
                            } finally {
                                to.lock.unlock();
                            }
                        }
                    } finally {
                        from.lock.unlock();
                    }
                }
                // Back off before retry to avoid livelock
                Thread.sleep((long) (Math.random() * 10));
            }
            return false; // Timed out, deadlock avoided
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("--- Q6 Alternative Concepts Execution ---");
        testBlockingQueue();

        TimedLockAccount a1 = new TimedLockAccount(1);
        TimedLockAccount a2 = new TimedLockAccount(2);

        Thread t1 = new Thread(() -> {
            try {
                boolean ok = TimedLockAccount.transfer(a1, a2, 1000);
                System.out.println("T1 transfer success: " + ok);
            } catch (InterruptedException ignored) {}
        });

        Thread t2 = new Thread(() -> {
            try {
                boolean ok = TimedLockAccount.transfer(a2, a1, 1000);
                System.out.println("T2 transfer success: " + ok);
            } catch (InterruptedException ignored) {}
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();
        System.out.println("Both transfers resolved cleanly without hanging in deadlock!");
    }
}
