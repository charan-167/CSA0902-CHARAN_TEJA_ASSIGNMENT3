package Q4_AnswerScriptScanning;

/**
 * Scanner station implemented by IMPLEMENTING Runnable.
 * Decouples the task logic from thread execution mechanics.
 */
public class ScannerStationRunnable implements Runnable {
    private final String stationName;
    private final int scriptsToScan;
    private int scriptsScanned = 0;

    public ScannerStationRunnable(String stationName, int scriptsToScan) {
        this.stationName = stationName;
        this.scriptsToScan = scriptsToScan;
    }

    @Override
    public void run() {
        System.out.printf("[%s] Running task on thread: %s%n",
                stationName, Thread.currentThread().getName());
        try {
            for (int i = 1; i <= scriptsToScan; i++) {
                Thread.sleep(15);
                scriptsScanned++;
            }
        } catch (InterruptedException e) {
            System.err.printf("[%s] Interrupted!%n", stationName);
            Thread.currentThread().interrupt();
        }
        System.out.printf("[%s] Finished scanning: %d scripts.%n", stationName, scriptsScanned);
    }

    public int getScriptsScanned() {
        return scriptsScanned;
    }
}
