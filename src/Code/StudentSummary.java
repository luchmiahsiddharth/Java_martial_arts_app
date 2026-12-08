package Code;

/** Attendance totals of ONE STUDENT across all their classes. */
public class StudentSummary extends AttendanceSummary {

    private final String username;
    private final String studentName;

    public StudentSummary(String username, String studentName) {
        this.username = username;
        this.studentName = studentName;
    }

    @Override
    public String[] columns() {
        return new String[]{"Username", "Student", "Classes", "Present", "Late", "Absent", "Attendance rate"};
    }

    @Override
    public Object[] toRow() {
        return new Object[]{username, studentName, getTotal(), getPresent(), getLate(), getAbsent(), getRateText()};
    }
}
