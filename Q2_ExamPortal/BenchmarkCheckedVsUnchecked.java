package Q2_ExamPortal;

/**
 * Benchmarks checked exceptions vs unchecked exceptions (RuntimeException)
 * and measures the memory/time impact of stack trace population (fillInStackTrace)
 * and deep exception chaining.
 */
public class BenchmarkCheckedVsUnchecked {
    static class CheckedEx extends Exception {
        CheckedEx(String m, Throwable c) { super(m, c); }
    }
    static class UncheckedEx extends RuntimeException {
        UncheckedEx(String m, Throwable c) { super(m, c); }
    }
    // Lightweight exception with no stack trace
    static class NoStackTraceEx extends RuntimeException {
        NoStackTraceEx(String m) { super(m, null, false, false); }
    }

    public static void main(String[] args) {
        int N = 100_000;
        System.out.println("--- Q2 Alternative Concept Benchmarks (N = " + N + ") ---");

        // 1. Checked exception with full stack trace and chaining
        long start1 = System.nanoTime();
        for (int i = 0; i < N; i++) {
            try {
                Exception root = new Exception("Root cause");
                throw new CheckedEx("High level checked", root);
            } catch (CheckedEx e) {
                // caught
            }
        }
        long timeChecked = System.nanoTime() - start1;

        // 2. Unchecked exception with full stack trace and chaining
        long start2 = System.nanoTime();
        for (int i = 0; i < N; i++) {
            try {
                RuntimeException root = new RuntimeException("Root cause");
                throw new UncheckedEx("High level unchecked", root);
            } catch (UncheckedEx e) {
                // caught
            }
        }
        long timeUnchecked = System.nanoTime() - start2;

        // 3. Exception without stack trace filling
        long start3 = System.nanoTime();
        for (int i = 0; i < N; i++) {
            try {
                throw new NoStackTraceEx("Lightweight unchecked");
            } catch (NoStackTraceEx e) {
                // caught
            }
        }
        long timeNoStack = System.nanoTime() - start3;

        System.out.printf("Checked with chaining & stack trace:   %.2f ms (%.3f µs/op)%n", timeChecked / 1e6, timeChecked / (double) N / 1e3);
        System.out.printf("Unchecked with chaining & stack trace: %.2f ms (%.3f µs/op)%n", timeUnchecked / 1e6, timeUnchecked / (double) N / 1e3);
        System.out.printf("Unchecked WITHOUT stack trace:         %.2f ms (%.3f µs/op)%n", timeNoStack / 1e6, timeNoStack / (double) N / 1e3);
    }
}
