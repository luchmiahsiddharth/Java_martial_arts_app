package Code;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
public class AttendanceFile {

    private static final String FILE_NAME = "Attendance.txt";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // READ: file -> list of objects
    public static List<AttendanceRecord> loadAll() throws IOException {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        Type listType = new TypeToken<List<AttendanceRecord>>() {}.getType();
        try (FileReader reader = new FileReader(file)) {
            List<AttendanceRecord> records = GSON.fromJson(reader, listType);
            return records != null ? records : new ArrayList<>();
        } catch (JsonSyntaxException e) {
            throw new IOException("Attendance.txt is damaged: " + e.getMessage());
        }
    }

    // WRITE: whole list -> file (overwrites it)
    public static void saveAll(List<AttendanceRecord> records) throws IOException {
        try (FileWriter writer = new FileWriter(FILE_NAME)) {
            GSON.toJson(records, writer);
        }
    }

    //  all records of one class
    public static List<AttendanceRecord> findByClass(String classId) throws IOException {
        List<AttendanceRecord> result = new ArrayList<>();
        for (AttendanceRecord r : loadAll()) {
            if (r.getClassId().equals(classId)) {
                result.add(r);
            }
        }
        return result;
    }

    // the record of one student in one class, or null if there is none
    public static AttendanceRecord find(List<AttendanceRecord> records, String classId, String username) {
        for (AttendanceRecord r : records) {
            if (r.getClassId().equals(classId) && r.getUsername().equals(username)) {
                return r;
            }
        }
        return null;
    }

    //next ID: A042 -> A043
    public static String nextId(List<AttendanceRecord> records) {
        int max = 0;
        for (AttendanceRecord r : records) {
            String id = r.getAttendanceId();
            if (id != null && id.matches("A\\d+")) {
                max = Math.max(max, Integer.parseInt(id.substring(1)));
            }
        }
        return String.format("A%03d", max + 1);
    }
        /**
     * Saves the attendance of one whole class.
     * The three lists are "parallel": index i in each list is the same student.
     * A student without a record gets a NEW record (add);
     * a student who already has one gets it CORRECTED, but only if something changed (update).
     *
     * @return {number of records added, number of records updated}
     */
    public static int[] saveClassAttendance(String classId, List<String> usernames, List<String> statuses,
                                            List<String> remarks, String officerUsername) throws IOException {
        List<AttendanceRecord> all = loadAll();          // 1. load
        LocalDateTime now = LocalDateTime.now();
        int added = 0;
        int updated = 0;

        for (int i = 0; i < usernames.size(); i++) {      // 2. modify the list
            String username = usernames.get(i);
            String status = statuses.get(i);
            String remark = remarks.get(i) == null ? "" : remarks.get(i).trim();

            AttendanceRecord existing = find(all, classId, username);
            if (existing == null) {
                all.add(new AttendanceRecord(nextId(all), classId, username, status, remark, officerUsername, now));
                added++;
            } else if (!existing.getStatus().equalsIgnoreCase(status) || !existing.getRemarks().equals(remark)) {
                existing.correct(status, remark, officerUsername, now);
                updated++;
            }
        }

        if (added > 0 || updated > 0) {
            saveAll(all);                                 // 3. save the whole list
        }
        return new int[]{added, updated};
    }
}