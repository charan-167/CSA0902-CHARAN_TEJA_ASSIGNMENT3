package Q2_ExamPortal;

import java.time.LocalDateTime;

/**
 * Controller Layer: Entry point from client/UI.
 * Catches checked domain exceptions, logs diagnostics (including chained root causes),
 * and formats user-friendly error responses for the UI.
 */
public class ExamController {
    private final ExamService examService = new ExamService();

    public void submitExam(String studentId, String courseCode, String examId,
                           String fileName, long fileSizeKb, LocalDateTime submissionTime) {
        System.out.println("\n--------------------------------------------------------------");
        System.out.printf("[Controller] Received submission request from %s for exam %s%n", studentId, examId);
        try {
            examService.processSubmission(studentId, courseCode, examId, fileName, fileSizeKb, submissionTime);
            System.out.println("[Controller] HTTP 200 OK: Your exam submission was recorded successfully!");
        } catch (ExamWindowClosedException ewce) {
            System.out.println("[Controller] HTTP 403 FORBIDDEN - UI Alert: " + ewce.getMessage());
        } catch (StudentNotRegisteredException snre) {
            System.out.println("[Controller] HTTP 401 UNAUTHORIZED - UI Alert: " + snre.getMessage());
        } catch (SubmissionStorageException sse) {
            System.out.println("[Controller] HTTP 507 INSUFFICIENT STORAGE - UI Alert: " + sse.getMessage());
            if (sse.getCause() != null) {
                System.out.printf("[Controller - Internal Diagnostic Log] Chained root cause: [%s] %s%n",
                        sse.getCause().getClass().getName(), sse.getCause().getMessage());
            }
        }
    }

    public static void main(String[] args) {
        ExamController controller = new ExamController();
        LocalDateTime now = LocalDateTime.now();

        // Scenario 1: Valid submission
        controller.submitExam("STD2024001", "CS101", "EXAM_MID", "midterm.pdf", 320, now);

        // Scenario 2: Exam window closed
        controller.submitExam("STD2024001", "CS101", "EXAM_MID", "midterm.pdf", 320, now.plusHours(2));

        // Scenario 3: Student not registered
        controller.submitExam("STD9999999", "CS101", "EXAM_MID", "midterm.pdf", 320, now);

        // Scenario 4: Storage failure (file size exceeded) with exception chaining
        controller.submitExam("STD2024002", "CS101", "EXAM_MID", "large_archive.pdf", 950, now);
    }
}
