package Q2_ExamPortal;

import java.io.IOException;

/**
 * Demonstrates the difference between chained exceptions and re-throwing without cause.
 * Shows what diagnostics and stack trace information are lost.
 */
public class ChainingLostEvidenceDemo {

    public static void saveWithChaining() throws SubmissionStorageException {
        try {
            throw new IOException("Kernel I/O Disk Full Error on Sector 402");
        } catch (IOException e) {
            // Chained properly
            throw new SubmissionStorageException("Could not store answer.pdf", e);
        }
    }

    public static void saveWithoutChaining() throws SubmissionStorageException {
        try {
            throw new IOException("Kernel I/O Disk Full Error on Sector 402");
        } catch (IOException e) {
            // Bad practice: swallowed original cause!
            throw new SubmissionStorageException("Could not store answer.pdf");
        }
    }

    public static void main(String[] args) {
        System.out.println("=== 1. WITH EXCEPTION CHAINING ===");
        try {
            saveWithChaining();
        } catch (SubmissionStorageException e) {
            System.out.println("Caught: " + e.getMessage());
            System.out.println("Underlying cause: " + e.getCause());
            System.out.println("Full chained stack trace:");
            e.printStackTrace(System.out);
        }

        System.out.println("\n=== 2. WITHOUT EXCEPTION CHAINING (CAUSE LOST) ===");
        try {
            saveWithoutChaining();
        } catch (SubmissionStorageException e) {
            System.out.println("Caught: " + e.getMessage());
            System.out.println("Underlying cause: " + e.getCause()); // Will print null!
            System.out.println("Root cause information 'Kernel I/O Disk Full Error' is completely LOST to sysadmins!");
            e.printStackTrace(System.out);
        }
    }
}
