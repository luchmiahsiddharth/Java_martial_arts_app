package Code;

/** Attendance totals of ONE CLASS (all its students). */
public class ClassSummary extends AttendanceSummary {

    private final String classId;
    private final String className;
    private final String instructorName;
    private final String date;

    public ClassSummary(String classId, String className, String instructorName, String date) {
        this.classId = classId;
        this.className = className;
        this.instructorName = instructorName;
        this.date = date;
    }

    @Override
    public String[] columns() {
        return new String[]{"Class ID", "Class", "Instructor", "Date", "Students", "Present", "Late", "Absent", "Attendance rate"};
    }

    @Override
    public Object[] toRow() {
        return new Object[]{classId, className, instructorName, date, getTotal(), getPresent(), getLate(), getAbsent(), getRateText()};
    }
}
