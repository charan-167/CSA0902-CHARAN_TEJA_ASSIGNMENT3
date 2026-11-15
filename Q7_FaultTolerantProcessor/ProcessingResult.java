package Q7_FaultTolerantProcessor;

public class ProcessingResult {
    public enum Status { SUCCESS, CORRUPT_DATA, MISSING_FILE, IO_ERROR }

    private final String studentId;
    private final String fileName;
    private final Status status;
    private final double totalScore;
    private final String grade;
    private final String errorMessage;

    private ProcessingResult(String studentId, String fileName, Status status,
                             double totalScore, String grade, String errorMessage) {
        this.studentId = studentId;
        this.fileName = fileName;
        this.status = status;
        this.totalScore = totalScore;
        this.grade = grade;
        this.errorMessage = errorMessage;
    }

    public static ProcessingResult success(String studentId, String fileName, double score, String grade) {
        return new ProcessingResult(studentId, fileName, Status.SUCCESS, score, grade, null);
    }

    public static ProcessingResult failure(String studentId, String fileName, Status status, String errorMessage) {
        return new ProcessingResult(studentId, fileName, status, 0.0, "N/A", errorMessage);
    }

    public String getStudentId() { return studentId; }
    public String getFileName() { return fileName; }
    public Status getStatus() { return status; }
    public double getTotalScore() { return totalScore; }
    public String getGrade() { return grade; }
    public String getErrorMessage() { return errorMessage; }
}
