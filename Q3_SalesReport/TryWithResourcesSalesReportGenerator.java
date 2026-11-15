package Q3_SalesReport;

import java.io.*;
import java.util.List;

/**
 * Version 2: Modern Java try-with-resources implementation.
 * Guarantees that every resource opened is safely closed in reverse order of declaration,
 * even if exceptions occur during iteration or parsing.
 */
public class TryWithResourcesSalesReportGenerator {

    public static void generateReport(List<File> storeFiles, File outputFile) throws IOException {
        System.out.println("\n[Try-With-Resources Report Generator] Starting execution...");
        double grandTotal = 0;

        // Writer managed by try-with-resources
        try (ResourceTracker.TrackedBufferedWriter writer =
                     new ResourceTracker.TrackedBufferedWriter(new FileWriter(outputFile), outputFile.getName())) {

            writer.write("=== DAILY CONSOLIDATED SALES REPORT ===\n");

            for (File file : storeFiles) {
                // Each reader managed by its own try-with-resources block
                try (ResourceTracker.TrackedBufferedReader reader =
                             new ResourceTracker.TrackedBufferedReader(new FileReader(file), file.getName())) {

                    String line;
                    double storeTotal = 0;
                    while ((line = reader.readLine()) != null) {
                        String[] parts = line.split(",");
                        if (parts.length >= 2) {
                            try {
                                double amount = Double.parseDouble(parts[1].trim());
                                storeTotal += amount;
                            } catch (NumberFormatException nfe) {
                                System.err.printf("[ERROR LOG] Parsing failed in file '%s' on row: '%s'. Auto-closing resource!%n",
                                        file.getName(), line);
                                throw new IllegalArgumentException("Corrupt sales data in " + file.getName(), nfe);
                            }
                        }
                    }
                    grandTotal += storeTotal;
                    writer.write(String.format("Store [%s] Total: $%.2f\n", file.getName(), storeTotal));
                } // reader is GUARANTEED to close here automatically, even on exception!
            }

            writer.write(String.format("GRAND TOTAL: $%.2f\n", grandTotal));
            System.out.printf("[Try-With-Resources Report Generator] Completed successfully. Total: $%.2f%n", grandTotal);
        } // writer is GUARANTEED to close here automatically
    }
}
