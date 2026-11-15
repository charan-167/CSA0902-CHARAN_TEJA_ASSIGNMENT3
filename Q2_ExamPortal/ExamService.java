package Q2_ExamPortal;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Service Layer: Enforces business logic (exam window, course registration)
 * and coordinates with the storage layer.
 */
public class ExamService {
    private final StorageLayer storageLayer = new StorageLayer();
    private final Set<String> registeredStudents = new HashSet<>();
    private final LocalDateTime examEndTime = LocalDateTime.now().plusMinutes(30);

    public ExamService() {
        registeredStudents.add("STD2024001");
        registeredStudents.add("STD2024002");
    }

    public void processSubmission(String studentId, String courseCode, String examId,
                                  String fileName, long fileSizeKb, LocalDateTime submissionTime)
            throws ExamWindowClosedException, StudentNotRegisteredException, SubmissionStorageException {

        // Rule 1: Validate exam window
        if (submissionTime.isAfter(examEndTime)) {
            throw new ExamWindowClosedException(examId, examEndTime.toString());
        }

        // Rule 2: Validate student registration
        if (!registeredStudents.contains(studentId)) {
            throw new StudentNotRegisteredException(studentId, courseCode);
        }

        // Rule 3: Persist submission (propagates SubmissionStorageException)
        storageLayer.persistSubmission(studentId, fileName, fileSizeKb);
    }
}
