package Q2_ExamPortal;

public class ExamWindowClosedException extends ExamException {
    private final String examId;
    private final String closureTimestamp;

    public ExamWindowClosedException(String examId, String closureTimestamp) {
        super(String.format("Exam '%s' window closed at %s. Submissions are no longer accepted.", examId, closureTimestamp));
        this.examId = examId;
        this.closureTimestamp = closureTimestamp;
    }

    public String getExamId() { return examId; }
    public String getClosureTimestamp() { return closureTimestamp; }
}
