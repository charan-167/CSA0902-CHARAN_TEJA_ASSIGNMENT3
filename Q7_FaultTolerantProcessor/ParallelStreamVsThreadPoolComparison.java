package Q7_FaultTolerantProcessor;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Alternative Concept for Q7:
 * Compares 3 approaches for processing 10,000 files:
 * 1. ExecutorService with FixedThreadPool(8)
 * 2. Parallel Streams (files.parallelStream())
 * 3. Creating 1 raw thread per file (Thread per task) - demonstrates thread overhead & OOM risk
 */
public class ParallelStreamVsThreadPoolComparison {

    public static void testParallelStream(List<File> files) {
        AtomicInteger success = new AtomicInteger(0);
        AtomicInteger failure = new AtomicInteger(0);

        long start = System.currentTimeMillis();
        // Processing via parallelStream()
        files.parallelStream().forEach(file -> {
            String studentId = file.getName().replace(".txt", "");
            ResultProcessorTask task = new ResultProcessorTask(file, studentId);
            ProcessingResult res = task.call();
            if (res.getStatus() == ProcessingResult.Status.SUCCESS) {
                success.incrementAndGet();
            } else {
                failure.incrementAndGet();
            }
        });
        long duration = System.currentTimeMillis() - start;
        System.out.printf("Parallel Stream (ForkJoinPool.commonPool()): %d ms | Success=%d, Failure=%d%n",
                duration, success.get(), failure.get());
    }

    public static void testOneThreadPerFile(List<File> files) throws InterruptedException {
        // Run on a smaller slice (e.g. 1000 files) because 10,000 threads causes OutOfMemoryError in JVM!
        int sampleSize = Math.min(1000, files.size());
        System.out.printf("\nTesting 1 raw thread per task (Sample size: %d threads)...%n", sampleSize);
        AtomicInteger count = new AtomicInteger(0);

        Thread[] threads = new Thread[sampleSize];
        long start = System.currentTimeMillis();
        for (int i = 0; i < sampleSize; i++) {
            File f = files.get(i);
            threads[i] = new Thread(() -> {
                String studentId = f.getName().replace(".txt", "");
                ResultProcessorTask task = new ResultProcessorTask(f, studentId);
                task.call();
                count.incrementAndGet();
            });
            threads[i].start();
        }

        for (Thread t : threads) {
            t.join();
        }
        long duration = System.currentTimeMillis() - start;
        System.out.printf("1-Thread-per-task for %d files: %d ms.%n", sampleSize, duration);
        System.out.printf("Projected memory for 10,000 threads: 10,000 * 1MB = ~10 GB RAM (JVM crash danger!)%n");
    }

    public static void main(String[] args) throws InterruptedException {
        File dir = new File(StudentScoreDataGenerator.BENCHMARK_DIR);
        if (!dir.exists()) {
            System.out.println("Please run FaultTolerantBatchEngine first to generate benchmark dataset.");
            return;
        }

        List<File> files = new ArrayList<>();
        File[] fArray = dir.listFiles((d, name) -> name.endsWith(".txt"));
        if (fArray != null) {
            for (File f : fArray) files.add(f);
        }

        System.out.printf("Loaded %d files for alternative comparison.%n", files.size());
        testParallelStream(files);
        testOneThreadPerFile(files);
    }
}
