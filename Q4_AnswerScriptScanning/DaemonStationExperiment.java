package Q4_AnswerScriptScanning;

/**
 * Demonstrates daemon thread behavior.
 * When main() ends and all remaining threads are daemons,
 * the JVM terminates immediately without waiting for daemon threads to finish.
 */
public class DaemonStationExperiment {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== DAEMON THREAD BEHAVIOR EXPERIMENT ===");
        Thread daemonStation = new Thread(() -> {
            System.out.println("[Daemon Station] Started scanning 100 scripts...");
            for (int i = 1; i <= 100; i++) {
                try {
                    Thread.sleep(50);
                    System.out.println("[Daemon Station] Scanned script " + i);
                } catch (InterruptedException e) {
                    break;
                }
            }
            System.out.println("[Daemon Station] FINISHED ALL SCRIPTS (Will NOT be reached if JVM exits early!)");
        }, "DaemonScanner");

        daemonStation.setDaemon(true); // Mark as daemon
        daemonStation.start();

        // Main thread sleeps briefly then terminates
        Thread.sleep(160);
        System.out.println("[Main Thread] Main thread has completed its work and is now exiting!");
        System.out.println("[Main Thread] JVM will now terminate, abruptly aborting the daemon thread.");
    }
}
