package eg.edu.benha.ele331.data;

import org.json.JSONArray;
import org.json.JSONObject;

import eg.edu.benha.ele331.model.Enrollment;

public final class EnrollmentsLoader {

    private EnrollmentsLoader() {
    }

    public static Enrollment[] load(String path) throws JsonError {
        JSONArray array = DataLoader.readArray(
                DataLoader.readFile(path), path);

        Enrollment[] result = new Enrollment[array.length()];

        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = DataLoader.requireObject(array, i, path);

            String studentId = DataLoader.requireString(
                    obj, "studentId", path, i);

            String courseId = DataLoader.requireString(
                    obj, "courseId", path, i);

            String semester = DataLoader.requireString(
                    obj, "semester", path, i);

            result[i] = new Enrollment(
                    studentId,
                    courseId,
                    semester
            );
        }

        return result;
    }
}