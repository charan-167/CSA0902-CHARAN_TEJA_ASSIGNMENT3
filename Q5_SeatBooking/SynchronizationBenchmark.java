package Q5_SeatBooking;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Student B Measurement: Processing 10,000 bookings with:
 * 1. Synchronized Method
 * 2. Synchronized Block (fine-grained lock per seat)
 * 3. ReentrantLock
 * 4. AtomicBoolean[] using compareAndSet()
 */
public class SynchronizationBenchmark {

    static final int TOTAL_BOOKINGS = 10_000;
    static final int SEATS = 500;
    static final int THREADS = 16;

    // 1. Synchronized Method
    static class SyncMethodBooking {
        private final boolean[] booked = new boolean[SEATS];
        private int count = 0;

        public synchronized boolean book(int seat) {
            if (!booked[seat]) {
                booked[seat] = true;
                count++;
                return true;
            }
            return false;
        }
        public int getCount() { return count; }
    }

    // 2. Synchronized Block on per-seat monitor
    static class SyncBlockBooking {
        private final boolean[] booked = new boolean[SEATS];
        private final Object[] locks = new Object[SEATS];
        private final AtomicInteger count = new AtomicInteger(0);

        public SyncBlockBooking() {
            for (int i = 0; i < SEATS; i++) locks[i] = new Object();
        }

        public boolean book(int seat) {
            synchronized (locks[seat]) {
                if (!booked[seat]) {
                    booked[seat] = true;
                    count.incrementAndGet();
                    return true;
                }
                return false;
            }
        }
        public int getCount() { return count.get(); }
    }

    // 3. ReentrantLock per seat
    static class ReentrantLockBooking {
        private final boolean[] booked = new boolean[SEATS];
        private final ReentrantLock[] locks = new ReentrantLock[SEATS];
        private final AtomicInteger count = new AtomicInteger(0);

        public ReentrantLockBooking() {
            for (int i = 0; i < SEATS; i++) locks[i] = new ReentrantLock();
        }

        public boolean book(int seat) {
            ReentrantLock lock = locks[seat];
            lock.lock();
            try {
                if (!booked[seat]) {
                    booked[seat] = true;
                    count.incrementAndGet();
                    return true;
                }
                return false;
            } finally {
                lock.unlock();
            }
        }
        public int getCount() { return count.get(); }
    }

    // 4. Lock-free AtomicBoolean[] using CAS
    static class AtomicBooking {
        private final AtomicBoolean[] booked = new AtomicBoolean[SEATS];
        private final AtomicInteger count = new AtomicInteger(0);

        public AtomicBooking() {
            for (int i = 0; i < SEATS; i++) booked[i] = new AtomicBoolean(false);
        }

        public boolean book(int seat) {
            if (booked[seat].compareAndSet(false, true)) {
                count.incrementAndGet();
                return true;
            }
            return false;
        }
        public int getCount() { return count.get(); }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("======================================================================");
        System.out.printf("  SYNCHRONIZATION STRATEGY BENCHMARK (%d requests, %d seats)%n",
                TOTAL_BOOKINGS, SEATS);
        System.out.println("======================================================================");

        // Benchmark 1: Synchronized Method
        SyncMethodBooking sm = new SyncMethodBooking();
        long t1 = benchmark((seat) -> sm.book(seat));
        System.out.printf("1. Synchronized Method:   %6.2f ms | Seats booked: %d%n", t1 / 1e6, sm.getCount());

        // Benchmark 2: Synchronized Block (Per-seat locks)
        SyncBlockBooking sb = new SyncBlockBooking();
        long t2 = benchmark((seat) -> sb.book(seat));
        System.out.printf("2. Synchronized Block:    %6.2f ms | Seats booked: %d%n", t2 / 1e6, sb.getCount());

        // Benchmark 3: ReentrantLock
        ReentrantLockBooking rl = new ReentrantLockBooking();
        long t3 = benchmark((seat) -> rl.book(seat));
        System.out.printf("3. ReentrantLock:         %6.2f ms | Seats booked: %d%n", t3 / 1e6, rl.getCount());

        // Benchmark 4: AtomicBoolean (CAS)
        AtomicBooking ab = new AtomicBooking();
        long t4 = benchmark((seat) -> ab.book(seat));
        System.out.printf("4. AtomicBoolean (CAS):   %6.2f ms | Seats booked: %d%n", t4 / 1e6, ab.getCount());
    }

    interface BookingAction {
        boolean book(int seat);
    }

    private static long benchmark(BookingAction action) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        long start = System.nanoTime();
        for (int i = 0; i < TOTAL_BOOKINGS; i++) {
            final int seat = i % SEATS;
            executor.submit(() -> action.book(seat));
        }
        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);
        return System.nanoTime() - start;
    }
}
