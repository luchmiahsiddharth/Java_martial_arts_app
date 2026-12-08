package Code;

/**
 * Counts PRESENT / LATE / ABSENT for one group of records.
 * It is ABSTRACT: a summary is always "of something" - of a student or of a class.
 * The subclasses decide what that something is and how the row looks.
 */
public abstract class AttendanceSummary implements Reportable {

    private int present = 0;
    private int late = 0;
    private int absent = 0;

    /** Adds one attendance result to the counters. */
    public void add(String status) {
        if (status.equals(AttendanceRecord.PRESENT)) {
            present++;
        } else if (status.equals(AttendanceRecord.LATE)) {
            late++;
        } else if (status.equals(AttendanceRecord.ABSENT)) {
            absent++;
        }
    }

    public int getPresent() { return present; }
    public int getLate()    { return late; }
    public int getAbsent()  { return absent; }
    public int getTotal()   { return present + late + absent; }

    /** Attendance rate in %: a LATE student still came, so present + late count as attended. */
    public double getRate() {
        if (getTotal() == 0) {
            return 0;
        }
        return (present + late) * 100.0 / getTotal();
    }

    /** "83.3%" */
    public String getRateText() {
        return String.format("%.1f%%", getRate());
    }

    // columns() and toRow() come from the Reportable interface.
    // This class does not write them - each subclass must (that is why it is abstract).
}
