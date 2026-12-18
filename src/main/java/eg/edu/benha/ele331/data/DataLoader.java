package eg.edu.benha.ele331.data;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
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

public class DataLoader {

    private static volatile DataSet data = DataSet.empty();

    public static synchronized void loadAll(String dataDirectory)
            throws JsonError {

        try {
            Path directory;

            try {
                directory = Paths.get(dataDirectory);
            } catch (InvalidPathException | NullPointerException e) {
                throw new JsonError(
                    "Invalid data directory path",
                    String.valueOf(dataDirectory),
                    0,
                    0
                );
            }

            Course[] courses = CoursesLoader.load(
                directory.resolve("courses.json").toString()
            );

            Student[] students = StudentsLoader.load(
                directory.resolve("students.json").toString()
            );

            Enrollment[] enrollments = EnrollmentsLoader.load(
                directory.resolve("enrollments.json").toString()
            );

            Building[] buildings = BuildingsLoader.load(
                directory.resolve("buildings.json").toString()
            );

            Road[] roads = RoadsLoader.load(
                directory.resolve("roads.json").toString()
            );

            Room[] rooms = RoomsLoader.load(
                directory.resolve("rooms.json").toString()
            );

            ExamSlot[] examSlots = ExamSlotsLoader.load(
                directory.resolve("exam_slots.json").toString()
            );

            Exam[] exams = ExamsLoader.load(
                directory.resolve("exams.json").toString()
            );

            DataValidator.validate(
                courses,
                students,
                enrollments,
                buildings,
                roads,
                rooms,
                examSlots,
                exams
            );

            data = new DataSet(
                courses,
                students,
                enrollments,
                buildings,
                roads,
                rooms,
                examSlots,
                exams
            );
        } catch (JsonError | RuntimeException error) {
            data = DataSet.empty();
            throw error;
        }
    }

    public static Course[] courses() {
        return data.courses.clone();
    }

    public static Student[] students() {
        return data.students.clone();
    }

    public static Enrollment[] enrollments() {
        return data.enrollments.clone();
    }

    public static Building[] buildings() {
        return data.buildings.clone();
    }

    public static Road[] roads() {
        return data.roads.clone();
    }

    public static Room[] rooms() {
        return data.rooms.clone();
    }

    public static ExamSlot[] examSlots() {
        return data.examSlots.clone();
    }

    public static Exam[] exams() {
        return data.exams.clone();
    }

    static String readFile(String path) throws JsonError {
        try {
            byte[] bytes = Files.readAllBytes(Paths.get(path));

            return new String(bytes, StandardCharsets.UTF_8);

        } catch (IOException | InvalidPathException
                 | NullPointerException e) {

            throw new JsonError(
                "Cannot read file: " + e.getMessage(),
                String.valueOf(path),
                0,
                0
            );
        }
    }

    static JSONArray readArray(String text, String path)
            throws JsonError {

        try {
            return new JSONArray(text);

        } catch (JSONException e) {
            throw new JsonError(
                "Invalid JSON array: " + e.getMessage(),
                path,
                0,
                0
            );
        }
    }

    static JSONObject requireObject(
            JSONArray array,
            int index,
            String path
    ) throws JsonError {

        try {
            return array.getJSONObject(index);

        } catch (JSONException e) {
            throw new JsonError(
                "Entry at index " + index
                    + " must be a JSON object",
                path,
                0,
                0
            );
        }
    }

    static String requireString(
            JSONObject obj,
            String key,
            String path,
            int index
    ) throws JsonError {

        if (!obj.has(key) || obj.isNull(key)) {
            throw new JsonError(
                "Missing required field '" + key
                    + "' at index " + index,
                path,
                0,
                0
            );
        }

        Object value = obj.get(key);

        if (!(value instanceof String)) {
            throw new JsonError(
                "Field '" + key
                    + "' must be a string at index " + index,
                path,
                0,
                0
            );
        }

        String text = ((String) value).trim();

        if (text.isEmpty()) {
            throw new JsonError(
                "Field '" + key
                    + "' must not be empty at index " + index,
                path,
                0,
                0
            );
        }

        return text;
    }

    static int requireInt(
            JSONObject obj,
            String key,
            String path,
            int index
    ) throws JsonError {

        if (!obj.has(key) || obj.isNull(key)) {
            throw new JsonError(
                "Missing required field '" + key
                    + "' at index " + index,
                path,
                0,
                0
            );
        }

        Object value = obj.get(key);

        if (value instanceof Integer) {
            return (Integer) value;
        }

        if (value instanceof Long) {
            long number = (Long) value;

            if (number >= Integer.MIN_VALUE
                    && number <= Integer.MAX_VALUE) {
                return (int) number;
            }
        }

        throw new JsonError(
            "Field '" + key
                + "' must be an integer at index " + index,
            path,
            0,
            0
        );
    }

    static String[] requireStringArray(
            JSONObject obj,
            String key,
            String path,
            int index
    ) throws JsonError {

        if (!obj.has(key) || obj.isNull(key)) {
            throw new JsonError(
                "Missing required field '" + key
                    + "' at index " + index,
                path,
                0,
                0
            );
        }

        Object value = obj.get(key);

        if (!(value instanceof JSONArray)) {
            throw new JsonError(
                "Field '" + key
                    + "' must be an array at index " + index,
                path,
                0,
                0
            );
        }

        JSONArray array = (JSONArray) value;
        String[] result = new String[array.length()];

        for (int i = 0; i < array.length(); i++) {

            Object item = array.get(i);

            if (!(item instanceof String)) {
                throw new JsonError(
                    "Field '" + key
                        + "' must contain only strings at index "
                        + index,
                    path,
                    0,
                    0
                );
            }

            String text = ((String) item).trim();

            if (text.isEmpty()) {
                throw new JsonError(
                    "Field '" + key
                        + "' must not contain empty strings at index "
                        + index,
                    path,
                    0,
                    0
                );
            }

            result[i] = text;
        }

        return result;
    }

    private static class DataSet {

        private final Course[] courses;
        private final Student[] students;
        private final Enrollment[] enrollments;
        private final Building[] buildings;
        private final Road[] roads;
        private final Room[] rooms;
        private final ExamSlot[] examSlots;
        private final Exam[] exams;

        private DataSet(
                Course[] courses,
                Student[] students,
                Enrollment[] enrollments,
                Building[] buildings,
                Road[] roads,
                Room[] rooms,
                ExamSlot[] examSlots,
                Exam[] exams
        ) {

            this.courses = courses.clone();
            this.students = students.clone();
            this.enrollments = enrollments.clone();
            this.buildings = buildings.clone();
            this.roads = roads.clone();
            this.rooms = rooms.clone();
            this.examSlots = examSlots.clone();
            this.exams = exams.clone();
        }

        private static DataSet empty() {
            return new DataSet(
                new Course[0],
                new Student[0],
                new Enrollment[0],
                new Building[0],
                new Road[0],
                new Room[0],
                new ExamSlot[0],
                new Exam[0]
            );
        }
    }
}