package Code;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FacilitiesStorage {

    private static final String INVENTORY_FILE = "Inventory.txt";
    private static final String ISSUES_FILE = "Facility_Issues.txt";

    private static Gson createGson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .disableHtmlEscaping()
                .create();
    }

    public static List<Equipment> loadInventory() throws IOException {
        Path path = Paths.get(INVENTORY_FILE);
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        String content = Files.readString(path, StandardCharsets.UTF_8).trim();
        if (content.isEmpty()) {
            return new ArrayList<>();
        }
        Type listType = new TypeToken<List<Equipment>>() {}.getType();
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            List<Equipment> list = new Gson().fromJson(reader, listType);
            return list != null ? list : new ArrayList<>();
        }
    }

    public static void saveInventory(List<Equipment> inventory) throws IOException {
        Path path = Paths.get(INVENTORY_FILE);
        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            createGson().toJson(inventory, writer);
        }
    }

    public static String generateNextEquipmentId(List<Equipment> inventory) {
        int highest = 0;
        for (Equipment item : inventory) {
            if (item != null && item.getEquipmentId() != null) {
                String id = item.getEquipmentId().trim();
                if (id.matches("EQ\\d{1,9}")) {
                    highest = Math.max(highest, Integer.parseInt(id.substring(2)));
                }
            }
        }
        return String.format("EQ%03d", highest + 1);
    }

    public static List<FacilityIssue> loadFacilityIssues() throws IOException {
        Path path = Paths.get(ISSUES_FILE);
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        String content = Files.readString(path, StandardCharsets.UTF_8).trim();
        if (content.isEmpty()) {
            return new ArrayList<>();
        }
        Type listType = new TypeToken<List<FacilityIssue>>() {}.getType();
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            List<FacilityIssue> list = new Gson().fromJson(reader, listType);
            return list != null ? list : new ArrayList<>();
        }
    }

    public static void saveFacilityIssues(List<FacilityIssue> issues) throws IOException {
        Path path = Paths.get(ISSUES_FILE);
        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            createGson().toJson(issues, writer);
        }
    }
}