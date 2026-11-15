package Q2_ExamPortal;

import java.io.IOException;

/**
 * Storage Layer: Interacts with the filesystem or cloud storage.
 * Encapsulates low-level IOExceptions into domain-specific SubmissionStorageException.
 */
public class StorageLayer {
    private static final long MAX_ALLOWED_KB = 500; // 500 KB limit

    public void persistSubmission(String studentId, String fileName, long fileSizeKb)
            throws SubmissionStorageException {
        try {
            if (fileSizeKb > MAX_ALLOWED_KB) {
                throw new IOException(String.format("Disk quota exceeded: file size %d KB exceeds storage limit of %d KB",
                        fileSizeKb, MAX_ALLOWED_KB));
            }
            if (fileName == null || !fileName.endsWith(".pdf")) {
                throw new IOException("Corrupt or invalid file format. Only valid PDF files are accepted.");
            }
            // Simulating successful disk write
            System.out.printf("[StorageLayer] Successfully persisted '%s' (%d KB) for student %s%n",
                    fileName, fileSizeKb, studentId);
        } catch (IOException ioe) {
            // Chaining the IOException as root cause
            throw new SubmissionStorageException("Could not store " + fileName + ": storage subsystem rejected upload.", ioe);
        }
    }
}
