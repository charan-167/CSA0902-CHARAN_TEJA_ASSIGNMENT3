package Q7_FaultTolerantProcessor;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Main Orchestrator for Q7:
 * Runs concurrent, fault-tolerant batch processing of student score files.
 * Uses ExecutorService, Callable, Future, and Concurrent collections.
 */
public class FaultTolerantBatchEngine {

    public static class BatchSummary {
        public int totalSubmitted = 0;
        public int successful = 0;
        public int corruptData = 0;
        public int missingFiles = 0;
        public int ioErrors = 0;
        public ConcurrentHashMap<String, AtomicInteger> gradeDistribution = new ConcurrentHashMap<>();
        public long durationMs = 0;

        public void printReport(String title) {
            System.out.println("===============================================================");
            System.out.println("            BATCH PROCESSING SUMMARY: " + title);
            System.out.println("===============================================================");
            System.out.println("Total Files Submitted:     " + totalSubmitted);
            System.out.println("Successfully Processed:    " + successful);
            System.out.println("Corrupt Data Files:        " + corruptData);
            System.out.println("Missing Files:             " + missingFiles);
            System.out.println("I/O Errors:                " + ioErrors);
            System.out.println("Execution Time:            " + durationMs + " ms");
            System.out.println("Grade Distribution:");
            gradeDistribution.forEach((grade, count) ->
                    System.out.printf("   Grade %s: %d students%n", grade, count.get()));
            System.out.println("Summary Invariant Verified: " +
                    (totalSubmitted == (successful + corruptData + missingFiles + ioErrors)));
            System.out.println("===============================================================\n");
        }
    }

    public static BatchSummary processBatch(List<File> files, int threadPoolSize)
            throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);
        ConcurrentLinkedQueue<ProcessingResult> resultsQueue = new ConcurrentLinkedQueue<>();
        BatchSummary summary = new BatchSummary();
        summary.totalSubmitted = files.size();

        long startTime = System.currentTimeMillis();

        // 1. Submit all Callable tasks
        List<Future<ProcessingResult>> futures = new ArrayList<>(files.size());
        for (File f : files) {
            String studentId = f.getName().replace(".txt", "");
            futures.add(executor.submit(new ResultProcessorTask(f, studentId)));
        }

        // 2. Collect results safely from Futures
        for (Future<ProcessingResult> future : futures) {
            ProcessingResult res = future.get(); // Never throws Exception because Callable catches internally
            resultsQueue.add(res);

            switch (res.getStatus()) {
                case SUCCESS:
                    summary.successful++;
                    summary.gradeDistribution
                            .computeIfAbsent(res.getGrade(), k -> new AtomicInteger(0))
                            .incrementAndGet();
                    break;
                case CORRUPT_DATA:
                    summary.corruptData++;
                    break;
                case MISSING_FILE:
                    summary.missingFiles++;
                    break;
                case IO_ERROR:
                    summary.ioErrors++;
                    break;
            }
        }

        executor.shutdown();
        executor.awaitTermination(60, TimeUnit.SECONDS);
        summary.durationMs = System.currentTimeMillis() - startTime;
        return summary;
    }

    public static void main(String[] args) throws IOException, InterruptedException, ExecutionException {
        System.out.println("===============================================================");
        System.out.println("   Q7: CONCURRENT, FAULT-TOLERANT SEMESTER RESULT PROCESSOR    ");
        System.out.println("===============================================================");

        // Step 1: Hand-Checked Control Set Validation (10 files)
        System.out.println("\n--- STAGE 3.1: HAND-CHECKED CONTROL SET VERIFICATION (10 Files) ---");
        StudentScoreDataGenerator.generateControlSet();
        List<File> controlFiles = new ArrayList<>();
        File controlDir = new File(StudentScoreDataGenerator.CONTROL_DIR);
        for (int i = 1; i <= 10; i++) {
            controlFiles.add(new File(controlDir, String.format("CTRL%03d.txt", i)));
        }

        BatchSummary controlSummary = processBatch(controlFiles, 2);
        controlSummary.printReport("Control Set (10 Files)");
        System.out.printf("Hand-checked verification: Success=%d (expected 7), Corrupt=%d (expected 2), Missing=%d (expected 1)%n",
                controlSummary.successful, controlSummary.corruptData, controlSummary.missingFiles);

        // Step 2: Generate 10,000 File Benchmark Dataset
        System.out.println("\n--- STAGE 3.2: GENERATING 10,000 DATASET ---");
        int N = 10_000;
        StudentScoreDataGenerator.generateDataset(N);

        List<File> benchmarkFiles = new ArrayList<>(N);
        File benchDir = new File(StudentScoreDataGenerator.BENCHMARK_DIR);
        for (int i = 1; i <= N; i++) {
            benchmarkFiles.add(new File(benchDir, String.format("STU%06d.txt", i)));
        }

        // Step 3: Measure execution times across 1, 2, 4, and 8 threads
        System.out.println("\n--- STAGE 3.3: BENCHMARKING THREAD POOLS (1, 2, 4, 8 THREADS) ---");
        int[] threadConfigs = {1, 2, 4, 8};
        long[] times = new long[threadConfigs.length];

        for (int i = 0; i < threadConfigs.length; i++) {
            int threads = threadConfigs[i];
            System.out.printf("Running benchmark with %d thread(s)...%n", threads);
            BatchSummary s = processBatch(benchmarkFiles, threads);
            times[i] = s.durationMs;
            System.out.printf("Result for %d thread(s): Time = %d ms | Success = %d | Corrupt = %d | Missing = %d%n",
                    threads, s.durationMs, s.successful, s.corruptData, s.missingFiles);
            if (threads == 8) {
                s.printReport("10,000 Files Final (8 Threads)");
            }
        }

        // Summary Table
        System.out.println("\n--- SCALABILITY & SPEEDUP SUMMARY TABLE ---");
        System.out.printf("%-10s | %-15s | %-15s | %-15s%n", "Threads", "Time (ms)", "Speedup vs 1T", "Throughput (files/s)");
        System.out.println("------------------------------------------------------------------");
        for (int i = 0; i < threadConfigs.length; i++) {
            double speedup = (double) times[0] / times[i];
            double throughput = (10_000.0 / times[i]) * 1000.0;
            System.out.printf("%-10d | %-15d | %-15.2fx | %-15.1f%n",
                    threadConfigs[i], times[i], speedup, throughput);
        }
    }
}
