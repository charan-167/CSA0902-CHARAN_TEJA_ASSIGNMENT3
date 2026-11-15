package Q3_SalesReport;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class SalesDataGenerator {
    public static final String DATA_DIR = "sales_data";

    public static void setupSampleFiles() throws IOException {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) dir.mkdirs();

        // Store 1: Valid sales
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(new File(dir, "store_1.txt")))) {
            bw.write("ITEM_A,150.0\nITEM_B,230.5\nITEM_C,45.0\n");
        }

        // Store 2: Valid sales
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(new File(dir, "store_2.txt")))) {
            bw.write("ITEM_D,500.0\nITEM_E,120.0\n");
        }

        // Store 3: Corrupt sales data (bad number format to trigger error during processing)
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(new File(dir, "store_3_corrupted.txt")))) {
            bw.write("ITEM_F,300.0\nITEM_G,INVALID_PRICE_999\nITEM_H,150.0\n");
        }

        // Store 4: Valid sales
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(new File(dir, "store_4.txt")))) {
            bw.write("ITEM_I,75.0\nITEM_J,850.0\n");
        }
    }
}
