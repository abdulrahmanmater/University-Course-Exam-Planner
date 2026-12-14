package eg.edu.benha.ele331.data;

import org.json.JSONArray;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.Student;

public final class StudentsLoader {

    private StudentsLoader() {
    }

    public static Student[] load(String path) throws JsonError {
        JSONArray array = DataLoader.readArray(
                DataLoader.readFile(path), path);

        Student[] result = new Student[array.length()];

        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = DataLoader.requireObject(array, i, path);

            String studentId = DataLoader.requireString(
                    obj, "studentId", path, i);

            String name = DataLoader.requireString(
                    obj, "name", path, i);

            String[] completedCourseIds =
                    DataLoader.requireStringArray(
                            obj, "completedCourseIds", path, i);

            result[i] = new Student(
                    studentId,
                    name,
                    completedCourseIds
            );
        }

        return result;
    }
}