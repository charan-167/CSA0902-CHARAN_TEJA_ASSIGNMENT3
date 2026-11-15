package Q2_ExamPortal;

public class StudentNotRegisteredException extends ExamException {
    private final String registerNumber;
    private final String courseCode;

    public StudentNotRegisteredException(String registerNumber, String courseCode) {
        super(String.format("Student '%s' is not registered for course '%s'.", registerNumber, courseCode));
        this.registerNumber = registerNumber;
        this.courseCode = courseCode;
    }

    public String getRegisterNumber() { return registerNumber; }
    public String getCourseCode() { return courseCode; }
}
