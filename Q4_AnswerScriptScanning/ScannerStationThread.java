package Q4_AnswerScriptScanning;

/**
 * Scanner station implemented by EXTENDING Thread.
 */
public class ScannerStationThread extends Thread {
    private final String stationName;
    private final int scriptsToScan;
    private int scriptsScanned = 0;

    public ScannerStationThread(String stationName, int scriptsToScan) {
        super(stationName);
        this.stationName = stationName;
        this.scriptsToScan = scriptsToScan;
    }

    @Override
    public void run() {
        System.out.printf("[%s] Started scanning on thread: %s (Priority: %d, Daemon: %b)%n",
                stationName, Thread.currentThread().getName(), getPriority(), isDaemon());
        try {
            for (int i = 1; i <= scriptsToScan; i++) {
                // Simulate time taken per script batch
                Thread.sleep(15);
                scriptsScanned++;
            }
        } catch (InterruptedException e) {
            System.err.printf("[%s] Interrupted!%n", stationName);
            Thread.currentThread().interrupt();
        }
        System.out.printf("[%s] Completed! Total scanned: %d%n", stationName, scriptsScanned);
    }

    public int getScriptsScanned() {
        return scriptsScanned;
    }
}
