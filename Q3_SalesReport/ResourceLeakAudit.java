package Q3_SalesReport;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class ResourceLeakAudit {

    public static void main(String[] args) throws IOException {
        System.out.println("===============================================================");
        System.out.println("        Q3 EXPERIMENTAL RESOURCE LEAK AUDIT & TESTING          ");
        System.out.println("===============================================================");

        SalesDataGenerator.setupSampleFiles();
        File validStore1 = new File(SalesDataGenerator.DATA_DIR, "store_1.txt");
        File validStore2 = new File(SalesDataGenerator.DATA_DIR, "store_2.txt");
        File corruptStore3 = new File(SalesDataGenerator.DATA_DIR, "store_3_corrupted.txt");
        File validStore4 = new File(SalesDataGenerator.DATA_DIR, "store_4.txt");

        List<File> validBatch = Arrays.asList(validStore1, validStore2, validStore4);
        List<File> failingBatch = Arrays.asList(validStore1, validStore2, corruptStore3, validStore4);

        File manualReport = new File("manual_report.txt");
        File modernReport = new File("modern_report.txt");

        // PART 1: Verification that both produce identical reports for valid inputs
        System.out.println("\n--- PART 1: Valid Execution Comparison ---");
        ResourceTracker.OPEN_HANDLES.set(0);
        ManualSalesReportGenerator.generateReport(validBatch, manualReport);
        System.out.println("Manual version open handles remaining after valid run: " + ResourceTracker.OPEN_HANDLES.get());

        ResourceTracker.OPEN_HANDLES.set(0);
        TryWithResourcesSalesReportGenerator.generateReport(validBatch, modernReport);
        System.out.println("Try-with-resources open handles remaining after valid run: " + ResourceTracker.OPEN_HANDLES.get());

        System.out.println("Both reports produced identically: " + (manualReport.length() == modernReport.length()));

        // PART 2: Failing execution with corrupt file injected
        System.out.println("\n--- PART 2: Failing Input Resource Leak Demonstration ---");

        // Test Manual Version on failing batch
        ResourceTracker.OPEN_HANDLES.set(0);
        try {
            ManualSalesReportGenerator.generateReport(failingBatch, manualReport);
        } catch (Exception e) {
            System.out.println("[Manual Caught Exception]: " + e.getMessage());
        }
        int manualLeakedHandles = ResourceTracker.OPEN_HANDLES.get();
        System.out.println(">>> [EVIDENCE] Files left unclosed by Manual Version: " + manualLeakedHandles);

        // Test Modern Try-With-Resources on failing batch
        ResourceTracker.OPEN_HANDLES.set(0);
        try {
            TryWithResourcesSalesReportGenerator.generateReport(failingBatch, modernReport);
        } catch (Exception e) {
            System.out.println("[Try-With-Resources Caught Exception]: " + e.getMessage());
        }
        int modernLeakedHandles = ResourceTracker.OPEN_HANDLES.get();
        System.out.println(">>> [EVIDENCE] Files left unclosed by Try-With-Resources: " + modernLeakedHandles);
    }
}
