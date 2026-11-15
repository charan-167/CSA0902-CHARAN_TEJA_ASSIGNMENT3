package Q4_AnswerScriptScanning;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Alternative Concept for Q4:
 * Using an ExecutorService with a Fixed Thread Pool (4 threads)
 * instead of manually instantiating and destroying Thread objects.
 */
public class ExecutorServiceScanningAlternative {

    public static void main(String[] args) throws InterruptedException {
        int totalScripts = 1000;
        int threadPoolSize = 4;
        System.out.printf("--- Scanning %d scripts using ExecutorService (Pool size: %d) ---%n",
                totalScripts, threadPoolSize);

        ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);
        AtomicInteger totalScanned = new AtomicInteger(0);

        long start = System.currentTimeMillis();
        // Submit 1000 script scanning tasks
        for (int i = 1; i <= totalScripts; i++) {
            final int scriptId = i;
            executor.submit(() -> {
                // Simulate scan work
                try {
                    Thread.sleep(1);
                } catch (InterruptedException ignored) {}
                totalScanned.incrementAndGet();
            });
        }

        executor.shutdown();
        boolean finished = executor.awaitTermination(30, TimeUnit.SECONDS);
        long duration = System.currentTimeMillis() - start;

        System.out.printf("Finished: %b. Total scripts scanned: %d. Time taken: %d ms%n",
                finished, totalScanned.get(), duration);
        System.out.printf("Theoretical batch completion: %d scripts / %d threads = ~%d batches.%n",
                totalScripts, threadPoolSize, totalScripts / threadPoolSize);
    }
}
