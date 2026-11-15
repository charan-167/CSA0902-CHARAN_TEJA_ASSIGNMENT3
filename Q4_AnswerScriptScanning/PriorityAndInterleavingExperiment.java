package Q4_AnswerScriptScanning;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PriorityAndInterleavingExperiment {

    static class InstrumentedStation extends Thread {
        private final String stationName;
        private final int count;
        private final List<String> finishOrderList;

        public InstrumentedStation(String name, int count, int priority, List<String> finishOrderList) {
            super(name);
            this.stationName = name;
            this.count = count;
            this.finishOrderList = finishOrderList;
            setPriority(priority);
        }

        @Override
        public void run() {
            long total = 0;
            // CPU and I/O work
            for (int i = 0; i < count; i++) {
                total += i;
                try {
                    Thread.sleep(2);
                } catch (InterruptedException ignored) {}
            }
            synchronized (finishOrderList) {
                finishOrderList.add(stationName);
            }
        }
    }

    public static void runTrial(int trialNum, boolean setPriorities) throws InterruptedException {
        List<String> finishOrder = Collections.synchronizedList(new ArrayList<>());
        // 4 Scanner stations
        InstrumentedStation s1 = new InstrumentedStation("Station-1", 20, setPriorities ? Thread.MIN_PRIORITY : Thread.NORM_PRIORITY, finishOrder);
        InstrumentedStation s2 = new InstrumentedStation("Station-2", 20, setPriorities ? 3 : Thread.NORM_PRIORITY, finishOrder);
        InstrumentedStation s3 = new InstrumentedStation("Station-3", 20, setPriorities ? 7 : Thread.NORM_PRIORITY, finishOrder);
        InstrumentedStation s4 = new InstrumentedStation("Station-4", 20, setPriorities ? Thread.MAX_PRIORITY : Thread.NORM_PRIORITY, finishOrder);

        s1.start();
        s2.start();
        s3.start();
        s4.start();

        // Join guarantees all stations finish before total is evaluated
        s1.join();
        s2.join();
        s3.join();
        s4.join();

        System.out.printf("Run %2d finish order: %s%n", trialNum, finishOrder);
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=======================================================================");
        System.out.println("   STUDENT B EXPERIMENT: 10 RUNS RECORDING SCANNER COMPLETION ORDER    ");
        System.out.println("=======================================================================");

        System.out.println("\n--- Part A: Default Priorities (Thread.NORM_PRIORITY = 5) ---");
        for (int i = 1; i <= 10; i++) {
            runTrial(i, false);
        }

        System.out.println("\n--- Part B: Differentiated Priorities (S1=1, S2=3, S3=7, S4=10) ---");
        for (int i = 1; i <= 5; i++) {
            runTrial(i, true);
        }
    }
}
