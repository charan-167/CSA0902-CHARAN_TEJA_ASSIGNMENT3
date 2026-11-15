package Q7_FaultTolerantProcessor;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class StudentScoreDataGenerator {
    public static final String BENCHMARK_DIR = "score_files_10000";
    public static final String CONTROL_DIR = "control_set_10";

    public static void generateDataset(int totalFiles) throws IOException {
        File dir = new File(BENCHMARK_DIR);
        if (!dir.exists()) dir.mkdirs();

        System.out.printf("Generating %d score files in '%s' directory...%n", totalFiles, BENCHMARK_DIR);

        for (int i = 1; i <= totalFiles; i++) {
            String studentId = String.format("STU%06d", i);
            File file = new File(dir, studentId + ".txt");

            // Inject 3% missing files (do not write to disk)
            if (i % 33 == 0) {
                if (file.exists()) file.delete();
                continue;
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                // Inject 3% corrupt files
                if (i % 25 == 0) {
                    // Corrupted score
                    bw.write("STUDENT:" + studentId + "\n");
                    bw.write("CS301=85\nCS302=CORRUPT_GRADE\nCS303=90\n");
                } else if (i % 50 == 0) {
                    // Out-of-bounds score
                    bw.write("STUDENT:" + studentId + "\n");
                    bw.write("CS301=75\nCS302=-15\nCS303=88\n");
                } else {
                    // Valid student record
                    bw.write("STUDENT:" + studentId + "\n");
                    int m1 = 50 + (i * 7) % 50;
                    int m2 = 45 + (i * 13) % 55;
                    int m3 = 60 + (i * 17) % 40;
                    bw.write(String.format("CS301=%d\nCS302=%d\nCS303=%d\n", m1, m2, m3));
                }
            }
        }
        System.out.println("Dataset generation complete.");
    }

    public static void generateControlSet() throws IOException {
        File dir = new File(CONTROL_DIR);
        if (!dir.exists()) dir.mkdirs();

        // 10 Hand-Checked Files:
        // 7 Valid, 2 Corrupt, 1 Missing
        for (int i = 1; i <= 10; i++) {
            String studentId = String.format("CTRL%03d", i);
            File f = new File(dir, studentId + ".txt");
            if (i == 10) {
                // Intentionally missing
                if (f.exists()) f.delete();
                continue;
            }
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(f))) {
                bw.write("STUDENT:" + studentId + "\n");
                if (i == 4) {
                    bw.write("CS301=90\nCS302=INVALID_SCORE\n"); // Corrupt format
                } else if (i == 8) {
                    bw.write("CS301=80\nCS302=150\n"); // Out of bounds (>100)
                } else {
                    bw.write("CS301=85\nCS302=75\nCS303=80\n"); // Valid (Average: 80 -> Grade A)
                }
            }
        }
        System.out.println("Hand-checked control set generated (7 Valid, 2 Corrupt, 1 Missing).");
    }
}
