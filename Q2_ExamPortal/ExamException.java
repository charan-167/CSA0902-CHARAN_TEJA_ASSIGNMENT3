package Q2_ExamPortal;

/**
 * Base checked exception for all business rule violations in the exam portal.
 */
public class ExamException extends Exception {
    public ExamException(String message) {
        super(message);
    }

    public ExamException(String message, Throwable cause) {
        super(message, cause);
    }
}
