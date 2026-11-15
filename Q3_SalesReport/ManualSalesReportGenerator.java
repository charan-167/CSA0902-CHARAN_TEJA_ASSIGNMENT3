package Q3_SalesReport;

import java.io.*;
import java.util.List;

/**
 * Version 1: Manual try-catch-finally resource management.
 * Demonstrates the common flaw where an exception during file processing
 * aborts execution before close() is invoked, or where a failure in finally skips closing other handles.
 */
public class ManualSalesReportGenerator {

    public static void generateReport(List<File> storeFiles, File outputFile) throws IOException {
        System.out.println("\n[Manual Report Generator] Starting execution...");
        ResourceTracker.TrackedBufferedWriter writer = null;
        double grandTotal = 0;

        try {
            writer = new ResourceTracker.TrackedBufferedWriter(new FileWriter(outputFile), outputFile.getName());
            writer.write("=== DAILY CONSOLIDATED SALES REPORT ===\n");

            for (File file : storeFiles) {
                // Bug in manual management: Stream opened inside loop without dedicated finally block
                ResourceTracker.TrackedBufferedReader reader =
                        new ResourceTracker.TrackedBufferedReader(new FileReader(file), file.getName());

                String line;
                double storeTotal = 0;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 2) {
                        try {
                            double amount = Double.parseDouble(parts[1].trim());
                            storeTotal += amount;
                        } catch (NumberFormatException nfe) {
                            // Student A Logging: Records which file caused failure
                            System.err.printf("[ERROR LOG] Parsing failed in file '%s' on row: '%s'. Aborting!%n",
                                    file.getName(), line);
                            // Throwing unchecked exception here skips reader.close()!
                            throw new IllegalArgumentException("Corrupt sales data in " + file.getName(), nfe);
                        }
                    }
                }
                grandTotal += storeTotal;
                writer.write(String.format("Store [%s] Total: $%.2f\n", file.getName(), storeTotal));

                // If exception occurs above, this close is never reached!
                reader.close();
            }

            writer.write(String.format("GRAND TOTAL: $%.2f\n", grandTotal));
            System.out.printf("[Manual Report Generator] Completed successfully. Total: $%.2f%n", grandTotal);

        } finally {
            // Only writer is closed in the outer finally block
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    System.err.println("Failed to close writer: " + e.getMessage());
                }
            }
        }
    }
}
