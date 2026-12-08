package Code;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * One class from Martial_Classes.txt.
 * Gson fills these fields by name and ignores the other keys (fee, students...).
 */
public class ScheduledClass {

    // team assumption (agreed in the group chat): every class lasts 1 hour
    public static final int DURATION_MINUTES = 60;

    private String classId;
    private String className;
    private String instructor;   // instructor's username
    private String date;         // "2026-10-26"
    private String time;         // "19:00"

    public String getClassId()    { return classId; }
    public String getClassName()  { return className; }
    public String getInstructor() { return instructor; }
    public String getDate()       { return date; }
    public String getTime()       { return time; }

    /** Cancelled classes have "-CANCELLED" added to their name by the instructor. */
    public boolean isCancelled() {
        return className != null && className.endsWith("-CANCELLED");
    }

    /** Date + time + 1 hour = when the class finishes. */
    public LocalDateTime getEnd() {
        return LocalDateTime.of(LocalDate.parse(date), LocalTime.parse(time)).plusMinutes(DURATION_MINUTES);
    }

    /** Attendance can only be taken after the class has finished. */
    public boolean hasEnded() {
        return !getEnd().isAfter(LocalDateTime.now());
    }

    /** "Muay Thai Pads" -> "Muay Thai", "Karate Beginners" -> "Karate". */
    public String getDiscipline() {
        String[] known = {"Kung Fu", "Muay Thai", "Karate", "Judo", "Taekwondo", "Kickboxing", "Jiu-Jitsu", "Boxing"};
        for (String d : known) {
            if (className.startsWith(d)) {
                return d;
            }
        }
        return className.split(" ")[0];   // fallback: first word of the name
    }
}
