package Q6_DeadlockAndTokenCounter.complete_code;

/**
 * Demonstrates what happens when 'while' is changed to 'if'.
 * If multiple consumers are waiting, one takes the token, but the second
 * resumes without re-evaluating condition (early wakeup), causing count to drop
 * below 0 or overwrite buffer slots (IndexOutOfBoundsException / corrupted count).
 */
public class TokenCounterWithIfFlaw {
    private final int[] buffer = new int[5];
    private int count = 0, in = 0, out = 0;

    // FLAWED: using 'if' instead of 'while'
    public synchronized void put(int token) throws InterruptedException {
        if (count == buffer.length) {
            wait();
        }
        buffer[in] = token;
        in = (in + 1) % buffer.length;
        count++;
        notifyAll();
    }

    // FLAWED: using 'if' instead of 'while'
    public synchronized int take() throws InterruptedException {
        if (count == 0) {
            wait();
        }
        int token = buffer[out];
        out = (out + 1) % buffer.length;
        count--;
        notifyAll();
        return token;
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("--- Running TokenCounter with IF instead of WHILE ---");
        for (int run = 1; run <= 5; run++) {
            final int currentRun = run;
            TokenCounterWithIfFlaw counter = new TokenCounterWithIfFlaw();
            int[] collected = new int[4]; // 4 competing consumers
            Thread cook = new Thread(() -> {
                try {
                    for (int t = 1; t <= 40; t++) {
                        counter.put(t);
                    }
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });

            Thread[] students = new Thread[4];
            for (int s = 0; s < 4; s++) {
                final int id = s;
                students[s] = new Thread(() -> {
                    try {
                        for (int k = 0; k < 10; k++) {
                            collected[id] += counter.take();
                        }
                    } catch (Exception e) {
                        System.err.printf("[FLAW DETECTED in Run %d] %s: %s%n", currentRun, e.getClass().getName(), e.getMessage());
                    }
                });
            }

            cook.start();
            for (Thread t : students) t.start();
            cook.join(500);
            for (Thread t : students) t.join(500);

            int sum = 0;
            for (int val : collected) sum += val;
            System.out.printf("Run %d: Sum collected = %d (Expected: 820)%n", run, sum);
        }
    }
}
