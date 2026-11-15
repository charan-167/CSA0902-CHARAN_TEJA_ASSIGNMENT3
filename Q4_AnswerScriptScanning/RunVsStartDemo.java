package Q4_AnswerScriptScanning;

/**
 * Demonstrates the difference between calling start() vs directly calling run().
 * Proves with Thread.currentThread().getName() that run() executes synchronously
 * on the caller's thread, whereas start() requests the OS thread scheduler to allocate a new thread.
 */
public class RunVsStartDemo {
    public static void main(String[] args) {
        System.out.println("=== 1. CALLING run() DIRECTLY (NO NEW THREAD) ===");
        ScannerStationThread directStation = new ScannerStationThread("Station-DirectRun", 5);
        System.out.println("Main thread before run(): " + Thread.currentThread().getName());
        directStation.run(); // Direct call
        System.out.println("Main thread after run(): " + Thread.currentThread().getName());

        System.out.println("\n=== 2. CALLING start() (SPAWNS ASYNCHRONOUS THREAD) ===");
        ScannerStationThread asyncStation = new ScannerStationThread("Station-AsyncStart", 5);
        System.out.println("Station state before start(): " + asyncStation.getState());
        asyncStation.start();
        System.out.println("Station state right after start(): " + asyncStation.getState());
        System.out.println("Is station alive? " + asyncStation.isAlive());

        try {
            asyncStation.join(); // Wait for station thread to terminate
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("Station state after join(): " + asyncStation.getState());
        System.out.println("Is station alive after join? " + asyncStation.isAlive());
    }
}
