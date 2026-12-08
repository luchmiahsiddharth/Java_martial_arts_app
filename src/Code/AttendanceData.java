package Code;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the other roles' files (classes, bookings, users).
 * The Attendance Officer only READS these files - it never changes them.
 */
public class AttendanceData {

    private static final Gson GSON = new Gson();

    /** All classes that are not cancelled. */
    public static List<ScheduledClass> loadClasses() throws IOException {
        Type listType = new TypeToken<List<ScheduledClass>>() {}.getType();
        List<ScheduledClass> result = new ArrayList<>();
        try (FileReader reader = new FileReader("Martial_Classes.txt")) {
            List<ScheduledClass> all = GSON.fromJson(reader, listType);
            for (ScheduledClass c : all) {
                if (!c.isCancelled()) {
                    result.add(c);
                }
            }
        }
        return result;
    }

    /** One class by its ID, or null if it doesn't exist / is cancelled. */
    public static ScheduledClass findClass(String classId) throws IOException {
        for (ScheduledClass c : loadClasses()) {
            if (c.getClassId().equals(classId)) {
                return c;
            }
        }
        return null;
    }

    /**
     * Usernames of students registered for a class:
     * every booking for that class whose status is NOT "Cancelled".
     */
    public static List<String> registeredStudents(String classId) throws IOException {
        List<String> usernames = new ArrayList<>();
        for (JsonElement e : readArray("Bookings.txt")) {
            JsonObject booking = e.getAsJsonObject();
            boolean sameClass = booking.get("classId").getAsString().equals(classId);
            boolean cancelled = booking.get("status").getAsString().equalsIgnoreCase("Cancelled");
            String username = booking.get("username").getAsString();
            if (sameClass && !cancelled && !usernames.contains(username)) {
                usernames.add(username);
            }
        }
        return usernames;
    }

    /** "dlim" -> "Daniel Lim". Returns the username itself if the user is not found. */
    public static String fullName(String username) throws IOException {
        for (JsonElement e : readArray("Users.txt")) {
            JsonObject user = e.getAsJsonObject();
            if (user.get("username").getAsString().equals(username)) {
                return user.get("firstName").getAsString() + " " + user.get("lastName").getAsString();
            }
        }
        return username;
    }

    /** Reads a .txt file that contains a JSON array: [ {...}, {...} ]. */
    private static JsonArray readArray(String fileName) throws IOException {
        File file = new File(fileName);
        if (!file.exists()) {
            throw new IOException(fileName + " was not found.");
        }
        try (FileReader reader = new FileReader(file)) {
            return JsonParser.parseReader(reader).getAsJsonArray();
        }
    }
}