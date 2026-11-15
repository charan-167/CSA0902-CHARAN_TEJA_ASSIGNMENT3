package Q7_FaultTolerantProcessor;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.concurrent.Callable;

/**
 * Callable task representing the processing of a single student script file.
 * Catches all errors internally so no failure escapes to crash worker threads or abort batch.
 */
public class ResultProcessorTask implements Callable<ProcessingResult> {
    private final File scriptFile;
    private final String expectedStudentId;

    public ResultProcessorTask(File scriptFile, String expectedStudentId) {
        this.scriptFile = scriptFile;
        this.expectedStudentId = expectedStudentId;
    }

    @Override
    public ProcessingResult call() {
        if (!scriptFile.exists()) {
            return ProcessingResult.failure(expectedStudentId, scriptFile.getName(),
                    ProcessingResult.Status.MISSING_FILE, "Script score file was not found on disk.");
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(scriptFile))) {
            String header = reader.readLine();
            if (header == null || !header.startsWith("STUDENT:")) {
                return ProcessingResult.failure(expectedStudentId, scriptFile.getName(),
                        ProcessingResult.Status.CORRUPT_DATA, "Missing or corrupt header record.");
            }

            String id = header.substring("STUDENT:".length()).trim();
            double total = 0.0;
            int count = 0;
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] tokens = line.split("=");
                if (tokens.length != 2) {
                    return ProcessingResult.failure(id, scriptFile.getName(),
                            ProcessingResult.Status.CORRUPT_DATA, "Malformed score token: " + line);
                }
                double marks;
                try {
                    marks = Double.parseDouble(tokens[1].trim());
                } catch (NumberFormatException nfe) {
                    return ProcessingResult.failure(id, scriptFile.getName(),
                            ProcessingResult.Status.CORRUPT_DATA, "Non-numeric score found: " + tokens[1]);
                }

                if (marks < 0.0 || marks > 100.0) {
                    return ProcessingResult.failure(id, scriptFile.getName(),
                            ProcessingResult.Status.CORRUPT_DATA, "Score out of valid bounds (0-100): " + marks);
                }
                total += marks;
                count++;
            }

            if (count == 0) {
                return ProcessingResult.failure(id, scriptFile.getName(),
                        ProcessingResult.Status.CORRUPT_DATA, "No course scores recorded in file.");
            }

            double average = total / count;
            String grade;
            if (average >= 90) grade = "S";
            else if (average >= 80) grade = "A";
            else if (average >= 70) grade = "B";
            else if (average >= 60) grade = "C";
            else if (average >= 50) grade = "D";
            else grade = "F";

            return ProcessingResult.success(id, scriptFile.getName(), total, grade);

        } catch (FileNotFoundException fnfe) {
            return ProcessingResult.failure(expectedStudentId, scriptFile.getName(),
                    ProcessingResult.Status.MISSING_FILE, fnfe.getMessage());
        } catch (IOException ioe) {
            return ProcessingResult.failure(expectedStudentId, scriptFile.getName(),
                    ProcessingResult.Status.IO_ERROR, ioe.getMessage());
        } catch (Exception ex) {
            return ProcessingResult.failure(expectedStudentId, scriptFile.getName(),
                    ProcessingResult.Status.CORRUPT_DATA, "Unexpected parsing exception: " + ex.getMessage());
        }
    }
}
