package eg.edu.benha.ele331.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.Building;
import eg.edu.benha.ele331.model.Course;
import eg.edu.benha.ele331.model.Enrollment;
import eg.edu.benha.ele331.model.Exam;
import eg.edu.benha.ele331.model.ExamSlot;
import eg.edu.benha.ele331.model.Road;
import eg.edu.benha.ele331.model.Room;
import eg.edu.benha.ele331.model.Student;

/**
 * The only entry point that reads the eight JSON files; JSON library imported in this package only.
 */
public class DataLoader {
    private static Course[] courses = new Course[0];
    private static Student[] students = new Student[0];
    private static Enrollment[] enrollments = new Enrollment[0];
    private static Building[] buildings = new Building[0];
    private static Road[] roads = new Road[0];
    private static Room[] rooms = new Room[0];
    private static ExamSlot[] examSlots = new ExamSlot[0];
    private static Exam[] exams = new Exam[0];

    public static void loadAll(String dataDirectory) throws JsonError {
        courses = CoursesLoader.load(dataDirectory + "/courses.json");
        students = StudentsLoader.load(dataDirectory + "/students.json");
        enrollments = EnrollmentsLoader.load(dataDirectory + "/enrollments.json");
        buildings = BuildingsLoader.load(dataDirectory + "/buildings.json");
        roads = RoadsLoader.load(dataDirectory + "/roads.json");
        rooms = RoomsLoader.load(dataDirectory + "/rooms.json");
        examSlots = ExamSlotsLoader.load(dataDirectory + "/exam_slots.json");
        exams = ExamsLoader.load(dataDirectory + "/exams.json");
    }

    public static Course[] courses() { return courses; }
    public static Student[] students() { return students; }
    public static Enrollment[] enrollments() { return enrollments; }
    public static Building[] buildings() { return buildings; }
    public static Road[] roads() { return roads; }
    public static Room[] rooms() { return rooms; }
    public static ExamSlot[] examSlots() { return examSlots; }
    public static Exam[] exams() { return exams; }

    static String readFile(String path) throws JsonError {
        try {
            byte[] bytes = Files.readAllBytes(Paths.get(path));
            return new String(bytes, "UTF-8");
        } catch (IOException e) {
            throw new JsonError("Cannot read file: " + e.getMessage(), path, 0, 0);
        }
    }

    static JSONArray readArray(String text, String path) throws JsonError {
        try {
            return new JSONArray(text);
        } catch (JSONException e) {
            throw new JsonError("Invalid JSON array: " + e.getMessage(), path, 0, 0);
        }
    }

    static String requireString(JSONObject obj, String key, String path, int index) throws JsonError {
        if (!obj.has(key) || obj.isNull(key)) {
            throw new JsonError("Missing required field '" + key + "' at index " + index, path, 0, 0);
        }
        Object value = obj.get(key);
        if (!(value instanceof String)) {
            throw new JsonError("Field '" + key + "' must be a string at index " + index, path, 0, 0);
        }
        String text = (String) value;
        if (text.trim().isEmpty()) {
            throw new JsonError("Field '" + key + "' must not be empty at index " + index, path, 0, 0);
        }
        return text;
    }

    static int requireInt(JSONObject obj, String key, String path, int index) throws JsonError {
        if (!obj.has(key) || obj.isNull(key)) {
            throw new JsonError("Missing required field '" + key + "' at index " + index, path, 0, 0);
        }
        Object value = obj.get(key);
        if (!(value instanceof Integer)) {
            throw new JsonError("Field '" + key + "' must be an integer at index " + index, path, 0, 0);
        }
        return ((Integer) value).intValue();
    }

    static String[] requireStringArray(JSONObject obj, String key, String path, int index) throws JsonError {
        if (!obj.has(key) || obj.isNull(key)) {
            throw new JsonError("Missing required field '" + key + "' at index " + index, path, 0, 0);
        }
        Object value = obj.get(key);
        if (!(value instanceof JSONArray)) {
            throw new JsonError("Field '" + key + "' must be an array at index " + index, path, 0, 0);
        }
        JSONArray array = (JSONArray) value;
        String[] result = new String[array.length()];
        for (int i = 0; i < array.length(); i++) {
            Object item = array.get(i);
            if (!(item instanceof String)) {
                throw new JsonError("Field '" + key + "' must contain only strings at index " + index, path, 0, 0);
            }
            String text = (String) item;
            if (text.trim().isEmpty()) {
                throw new JsonError("Field '" + key + "' must not contain empty strings at index " + index, path, 0, 0);
            }
            result[i] = text;
        }
        return result;
    }
}
